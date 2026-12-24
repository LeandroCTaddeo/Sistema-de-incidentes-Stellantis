package ar.com.sistemaincidentes.api.security;

import ar.com.sistemaincidentes.api.usuarios.UsuarioService;
import ar.com.sistemaincidentes.api.web.RecursoNoEncontradoException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.*;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class ControlesApi {
    private static final System.Logger LOG = System.getLogger("auditoria.api");
    private final Ventana limites = new Ventana(System::currentTimeMillis);

    @Bean
    FilterRegistrationBean<Filter> perimetro(Environment config) {
        int maximo = limite(config, "API_IP_RPM", 600);
        int carga = limite(config, "API_UPLOAD_RPM", 60);
        var registro = new FilterRegistrationBean<Filter>();
        registro.setOrder(-200);
        registro.setFilter((req, res, chain) -> {
            var r = (HttpServletRequest)req;
            var out = (HttpServletResponse)res;
            out.setHeader("Cache-Control", "no-store");
            out.setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
            out.setHeader("Referrer-Policy", "no-referrer");
            try {
                if (r.getHeader("Origin") != null || "OPTIONS".equals(r.getMethod())) {
                    out.setStatus(403);
                    return;
                }
                if (bloqueado(out, limites.esperar("ip:" + r.getRemoteAddr(), maximo))) return;
                if ("POST".equals(r.getMethod()) && bloqueado(out,
                        limites.esperar("alta:" + r.getRemoteAddr(), carga))) return;
                chain.doFilter(req,res);
            } finally {
                if (out.getStatus() >= 400 || !"GET".equals(r.getMethod()))
                    LOG.log(System.Logger.Level.INFO, "operacion={0} estado={1}", r.getMethod(), out.getStatus());
            }
        });
        return registro;
    }

    @Bean
    WebMvcConfigurer verificarCuenta(UsuarioService usuarios, Environment env) {
        int lecturas = limite(env, "API_READ_RPM", 240);
        int cambios = limite(env, "API_WRITE_RPM", 30);
        return new WebMvcConfigurer() {
            @Override public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new HandlerInterceptor() {
                    @Override public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                        var principal = req.getUserPrincipal();
                        if (principal == null) { res.setStatus(401); return false; }
                        boolean lectura = "GET".equals(req.getMethod());
                        if (bloqueado(res, limites.esperar((lectura ? "r:" : "w:") + principal.getName(),
                                lectura ? lecturas : cambios))) return false;
                        try {
                            var actual = usuarios.obtenerActual(principal.getName());
                            if (rolValido(actual.rol(), req.isUserInRole("ADMIN"), req.isUserInRole("EMPLOYEE")))
                                return true;
                        } catch (RecursoNoEncontradoException | IllegalArgumentException e) {
                            // La cuenta dejó de estar habilitada.
                        }
                        res.setStatus(403);
                        return false;
                    }
                }).addPathPatterns("/api/**").excludePathPatterns("/api/health");
            }
        };
    }

    static boolean rolValido(String rol, boolean admin, boolean empleado) {
        return admin ? "ADMIN".equalsIgnoreCase(rol) : empleado && "EMPLEADO".equalsIgnoreCase(rol);
    }

    private static boolean bloqueado(HttpServletResponse res, int espera) {
        if (espera <= 0) return false;
        res.setStatus(429);
        res.setHeader("Retry-After", Integer.toString(espera));
        return true;
    }

    private static int limite(Environment env, String variable, int valor) {
        int max = env.getProperty(variable, Integer.class, valor);
        if (max < 1 || max > 100000) throw new IllegalArgumentException(variable);
        return max;
    }
}
