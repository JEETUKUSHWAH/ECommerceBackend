package com.e_commerce.ECommerceBackend.Service;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
@Getter
public class CookieService {

    private final boolean cookieHttpOnly;
    private final boolean cookieSecure;
    private final String cookieDomain;
    private final String cookieSameSite;

    public CookieService(

            @Value("${app.jwt.cookie-http-only}") boolean cookieHttpOnly,
            @Value("${app.jwt.cookie-secure}") boolean cookieSecure,
            @Value("${app.jwt.cookie-domain}") String cookieDomain,
            @Value("${app.jwt.cookie-same-site}") String cookieSameSite

    ){

        this.cookieSecure=cookieSecure;
        this.cookieDomain=cookieDomain;
        this.cookieSameSite=cookieSameSite;
        this.cookieHttpOnly=cookieHttpOnly;
    }

    public void attachRefreshCookie(HttpServletResponse response,String name, String value, String path ,int maxAge){

        var responseCookieBuilder = ResponseCookie.from(name, value)
                .httpOnly(cookieHttpOnly)
                .secure(cookieSecure)
                .path(path)
                .maxAge(maxAge)
                .sameSite(cookieSameSite);

        if (cookieDomain!=null && !cookieDomain.isBlank()){
            responseCookieBuilder.domain(cookieDomain);
        }

        ResponseCookie responseCookie = responseCookieBuilder.build();
        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString());

    }


    public void clearRefreshCookie(HttpServletResponse response,String name, String path){
        var responseCookieBuilder = ResponseCookie.from(name, "")
                .httpOnly(cookieHttpOnly)
                .secure(cookieSecure)
                .path(path)
                .maxAge(0)
                .sameSite(cookieSameSite);

        if (cookieDomain!=null && !cookieDomain.isBlank()){
            responseCookieBuilder.domain(cookieDomain);
        }

        ResponseCookie responseCookie = responseCookieBuilder.build();
        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString());
    }

    public void addNoStoreHeaders(HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader("Pragma", "no-cache");
    }

}
