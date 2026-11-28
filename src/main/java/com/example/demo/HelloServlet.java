package com.example.demo;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(
    name = "HelloServlet",
    urlPatterns = {"/hello"}
)
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Logger logger =
        LogManager.getLogger(HelloServlet.class);

    @Override
    public void init() throws ServletException {
        logger.info("Log enrichment demo application initialized");
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        String requestId = UUID.randomUUID().toString();
        String name = request.getParameter("name");

        if (name == null || name.isBlank()) {
            name = "Dynatrace";
        }

        logger.info(
            "Request received: requestId={}, method={}, uri={}, name={}",
            requestId,
            request.getMethod(),
            request.getRequestURI(),
            name
        );

        simulateBusinessLogic(requestId);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);

        response.getWriter().printf(
            """
            {
              "message": "Hello, %s",
              "requestId": "%s",
              "timestamp": "%s"
            }
            """,
            escapeJson(name),
            requestId,
            Instant.now()
        );

        logger.info(
            "Request completed: requestId={}, status={}",
            requestId,
            response.getStatus()
        );
    }

    private void simulateBusinessLogic(String requestId) {

        logger.debug(
            "Business processing started: requestId={}",
            requestId
        );

        try {
            Thread.sleep(100);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            logger.warn(
                "Business processing interrupted: requestId={}",
                requestId,
                exception
            );
        }

        logger.info(
            "Business processing completed: requestId={}",
            requestId
        );
    }

    private String escapeJson(String value) {
        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"");
    }
}
