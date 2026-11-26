
package com.assurance.config;

import java.io.IOException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.assurance.repository.UtilisateurRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Vérifie qu'un utilisateur déjà connecté possède
 * toujours un compte actif.
 *
 * Si son compte est désactivé, sa session est invalidée
 * et il est redirigé vers la page de connexion.
 */
public class CompteActifFilter extends OncePerRequestFilter {

    private final UtilisateurRepository utilisateurRepository;

    // Le repository permet de vérifier l'état du compte en base.
    public CompteActifFilter(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Récupérer l'utilisateur authentifié.
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        // 2. Vérifier uniquement les utilisateurs connectés.
        // On ignore les visiteurs anonymes.
        if (auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {

            String email = auth.getName();

            // 3. Vérifier le statut actuel dans MySQL.
            // Si le compte n'existe plus, on refuse aussi l'accès.
            boolean compteActif = utilisateurRepository
                    .findByEmail(email)
                    .map(u -> u.isActif())
                    .orElse(false);

            if (!compteActif) {

                // 4. Invalider la session existante.
                HttpSession session = request.getSession(false);

                if (session != null) {
                    session.invalidate();
                }

                // 5. Supprimer l'authentification.
                SecurityContextHolder.clearContext();

                // 6. Rediriger vers la connexion.
                response.sendRedirect(
                        request.getContextPath() + "/login?desactive");

                return;
            }
        }

        // Compte actif : la requête continue normalement.
        filterChain.doFilter(request, response);
    }
}
