package com.assurance.controller;

import com.assurance.model.Utilisateur;
import com.assurance.service.AiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class AssistantController {

    private final AiService aiService;

    public AssistantController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/client/assistant")
    public String afficherAssistant(@RequestParam(value = "reset", required = false) String reset,
                                    Authentication auth,
                                    HttpSession session,
                                    Model model) {
        if ("1".equals(reset)) {
            session.removeAttribute("historiqueChat");
            return "redirect:/client/assistant";
        }

        Utilisateur client = aiService.trouverUtilisateurParEmail(auth.getName());
        @SuppressWarnings("unchecked")
        List<String[]> historique = (List<String[]>) session.getAttribute("historiqueChat");

        model.addAttribute("utilisateur", client);
        model.addAttribute("historique", historique);
        return "client/assistant";
    }

    @PostMapping("/client/assistant")
    public String poserQuestion(@RequestParam("question") String question,
                                Authentication auth,
                                HttpSession session) {
        if (question != null && !question.trim().isEmpty()) {
            Utilisateur client = aiService.trouverUtilisateurParEmail(auth.getName());

            @SuppressWarnings("unchecked")
            List<String[]> historique = (List<String[]>) session.getAttribute("historiqueChat");
            if (historique == null) {
                historique = new ArrayList<>();
            }

            String reponse = aiService.poserQuestion(client, question.trim());
            historique.add(new String[]{question.trim(), reponse});
            session.setAttribute("historiqueChat", historique);
        }
        return "redirect:/client/assistant";
    }
}