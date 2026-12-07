package com.example;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@WebServlet(name = "CourseRegistrationServlet", urlPatterns = {"/register", "/registrations", "/cancel"})
public class CourseRegistrationServlet extends HttpServlet {

    // Demo storage only: registrations remain while the web application is running.
    private static final List<Registration> REGISTRATIONS = new CopyOnWriteArrayList<>();

    private static final String[] COURSES = {
        "Java Programming", "Python Programming", "Web Development",
        "Database Management", "Cloud Computing", "Data Structures"
    };

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        if ("/cancel".equals(path)) {
            String id = request.getParameter("id");
            REGISTRATIONS.removeIf(r -> r.id().equals(id));
            response.sendRedirect(request.getContextPath() + "/registrations?message=Registration+cancelled");
            return;
        }

        if ("/registrations".equals(path)) {
            showRegistrations(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String name = clean(request.getParameter("studentName"));
        String email = clean(request.getParameter("email"));
        String studentId = clean(request.getParameter("studentId"));
        String course = clean(request.getParameter("course"));

        if (name.isBlank() || email.isBlank() || studentId.isBlank() || course.isBlank()
                || !isValidCourse(course) || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=Please+enter+valid+details");
            return;
        }

        boolean duplicate = REGISTRATIONS.stream()
                .anyMatch(r -> r.studentId().equalsIgnoreCase(studentId)
                        && r.course().equalsIgnoreCase(course));

        if (duplicate) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=You+are+already+registered+for+this+course");
            return;
        }

        REGISTRATIONS.add(new Registration(
                Long.toString(System.currentTimeMillis()) + "-" + REGISTRATIONS.size(),
                name, email, studentId, course
        ));

        response.sendRedirect(request.getContextPath() + "/registrations?message=Registration+successful");
    }

    private void showRegistrations(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        String context = request.getContextPath();

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Course Registrations</title><style>");
            out.println("body{font-family:Arial,sans-serif;background:#f2f5fa;margin:0;padding:30px;color:#243047}");
            out.println(".wrap{max-width:1050px;margin:auto;background:white;padding:28px;border-radius:14px;box-shadow:0 5px 22px #0001}");
            out.println("h1{color:#244a83}table{width:100%;border-collapse:collapse;margin-top:20px}th,td{padding:12px;border-bottom:1px solid #e4e9f1;text-align:left}th{background:#edf3fb}");
            out.println("a.btn{display:inline-block;background:#2459a6;color:white;padding:9px 13px;border-radius:7px;text-decoration:none}a.cancel{color:#b42318}");
            out.println(".msg{color:#147d45;background:#e9f8ef;padding:10px;border-radius:7px}</style></head><body><div class='wrap'>");
            out.println("<h1>Course Registrations</h1>");
            String message = request.getParameter("message");
            if (message != null) out.println("<p class='msg'>" + escape(message) + "</p>");
            out.println("<a class='btn' href='" + context + "/index.html'>Register for a Course</a>");
            out.println("<table><tr><th>Student Name</th><th>Student ID</th><th>Email</th><th>Course</th><th>Action</th></tr>");

            if (REGISTRATIONS.isEmpty()) {
                out.println("<tr><td colspan='5'>No registrations found.</td></tr>");
            } else {
                for (Registration r : REGISTRATIONS) {
                    out.println("<tr><td>" + escape(r.studentName()) + "</td><td>" + escape(r.studentId())
                            + "</td><td>" + escape(r.email()) + "</td><td>" + escape(r.course())
                            + "</td><td><a class='cancel' href='" + context + "/cancel?id="
                            + URLEncoder.encode(r.id(), StandardCharsets.UTF_8)
                            + "' onclick='return confirm(\"Cancel this registration?\")'>Cancel</a></td></tr>");
                }
            }
            out.println("</table></div></body></html>");
        }
    }

    private boolean isValidCourse(String course) {
        for (String item : COURSES) if (item.equals(course)) return true;
        return false;
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#x27;");
    }

    private record Registration(String id, String studentName, String email,
                                String studentId, String course) { }
}
