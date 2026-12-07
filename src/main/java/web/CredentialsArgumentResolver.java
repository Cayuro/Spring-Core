package web;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import services.Credentials;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Extrae HTTP Basic (Authorization: Basic base64(username:password)) e inyecta Credentials
 * directamente en los métodos de los controllers (DRY).
 */
public class CredentialsArgumentResolver implements HandlerMethodArgumentResolver {
    private static final String BASIC_PREFIX = "Basic ";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return Credentials.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        String header = webRequest.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BASIC_PREFIX)) {
            throw new SecurityException("Missing or invalid Authorization header");
        }
        String decoded;
        try {
            byte[] bytes = Base64.getDecoder().decode(header.substring(BASIC_PREFIX.length()).trim());
            decoded = new String(bytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new SecurityException("Malformed Basic authorization header");
        }
        int separator = decoded.indexOf(':');
        if (separator <= 0) {
            throw new SecurityException("Malformed Basic authorization credentials");
        }
        return new Credentials(decoded.substring(0, separator), decoded.substring(separator + 1));
    }
}
