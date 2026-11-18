package com.assurance.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.assurance.dao.ClientDAO;
import com.assurance.model.Client;

/**
 * Servlet de test : vérifie que Tomcat répond et que MySQL est interrogé via un DAO.
 * Adresse : http://localhost:8080/Projet_JEE_Assurance_GSI_M/ping
 */
@WebServlet("/ping")
public class PingServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ClientDAO clientDAO = new ClientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        try {
            List<Client> clients = clientDAO.findAll();
            out.println("OK : Tomcat répond et MySQL a été interrogé via ClientDAO.");
            out.println("Nombre de clients en base : " + clients.size());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("ERREUR : " + e.getMessage());
        }
    }
}
