package com.assurance.filter;

import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.assurance.model.Role;
import com.assurance.model.Utilisateur;

@WebFilter(urlPatterns = {"/dashboard", "/client/*", "/agent/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) 
            throws IOException, ServletException {
        
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        Utilisateur currentUser = (session != null) ? (Utilisateur) session.getAttribute("currentUser") : null;
        String path = request.getRequestURI().substring(request.getContextPath().length());

        // 1. Non authentifié -> redirection vers /login
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Role role = currentUser.getRole();
        if (role == null) {
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 2. Contrôle de cloisonnement par rôle
        if (path.startsWith("/admin") && role != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");
            return;
        }

        if (path.startsWith("/agent") && role != Role.AGENT && role != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux agents.");
            return;
        }

        if (path.startsWith("/client") && role != Role.CLIENT) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux clients.");
            return;
        }

        // 3. En-têtes anti-cache (empêche le retour arrière après déconnexion)
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Accès autorisé
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}