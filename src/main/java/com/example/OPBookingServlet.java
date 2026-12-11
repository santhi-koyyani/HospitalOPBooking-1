package com.example;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/appointments")
public class OPBookingServlet extends HttpServlet {
    private static final List<Appointment> appointments =
            Collections.synchronizedList(new ArrayList<Appointment>());
    private static final AtomicInteger nextToken = new AtomicInteger(1001);

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String name = clean(req.getParameter("patientName"));
        String phone = clean(req.getParameter("phone"));
        String department = clean(req.getParameter("department"));
        String doctor = clean(req.getParameter("doctor"));
        String dateText = clean(req.getParameter("visitDate"));
        String slot = clean(req.getParameter("slot"));

        if (name.isEmpty() || phone.isEmpty() || department.isEmpty()
                || doctor.isEmpty() || dateText.isEmpty() || slot.isEmpty()) {
            resp.sendError(400, "Please complete all fields.");
            return;
        }
        try {
            LocalDate date = LocalDate.parse(dateText);
            if (date.isBefore(LocalDate.now())) {
                resp.sendError(400, "Please choose today or a future date.");
                return;
            }
            int token = nextToken.getAndIncrement();
            Appointment appointment = new Appointment(token, name, phone,
                    department, doctor, date, slot);
            appointments.add(appointment);
            resp.sendRedirect(req.getContextPath() + "/appointments?token=" + token);
        } catch (Exception e) {
            resp.sendError(400, "Please enter a valid appointment date.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        String tokenText = req.getParameter("token");
        Appointment latest = findByToken(tokenText);

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
        out.println("<title>Hospital OP Advance Booking</title><link rel='stylesheet' href='style.css'>");
        out.println("</head><body><header><h1>Hospital OP Advance Booking</h1>");
        out.println("<p>Book your OP appointment before visiting the hospital</p></header><main>");

        if (latest != null) {
            out.println("<section class='slip'><h2>OP Appointment Slip</h2>");
            out.println("<div class='token'>Token No: " + latest.getToken() + "</div>");
            out.println("<p><b>Patient:</b> " + esc(latest.getPatientName()) + "</p>");
            out.println("<p><b>Phone:</b> " + esc(latest.getPhone()) + "</p>");
            out.println("<p><b>Department:</b> " + esc(latest.getDepartment()) + "</p>");
            out.println("<p><b>Doctor:</b> " + esc(latest.getDoctor()) + "</p>");
            out.println("<p><b>Visit Date:</b> " + latest.getVisitDate() + "</p>");
            out.println("<p><b>Time Slot:</b> " + esc(latest.getSlot()) + "</p>");
            out.println("<p class='hint'>Please arrive before your selected slot and follow hospital staff instructions.</p>");
            out.println("<button onclick='window.print()'>Print OP Slip</button></section>");
        }

        out.println("<section class='panel'><h2>Book OP Appointment</h2>");
        out.println("<form method='post' action='appointments'>");
        out.println("<label>Patient Name<input name='patientName' required maxlength='80'></label>");
        out.println("<label>Phone Number<input name='phone' required maxlength='20' inputmode='tel'></label>");
        out.println("<label>Department<select name='department' required>"
                + "<option value=''>Select Department</option>"
                + "<option>General Medicine</option><option>Paediatrics</option>"
                + "<option>Gynaecology</option><option>Orthopaedics</option>"
                + "<option>Dermatology</option><option>ENT</option></select></label>");
        out.println("<label>Doctor Name<input name='doctor' required maxlength='80' placeholder='Enter hospital-listed doctor'></label>");
        out.println("<label>Appointment Date<input type='date' name='visitDate' min='" + LocalDate.now() + "' required></label>");
        out.println("<label>Time Slot<select name='slot' required>"
                + "<option value=''>Select Slot</option><option>09:00 AM - 10:00 AM</option>"
                + "<option>10:00 AM - 11:00 AM</option><option>11:00 AM - 12:00 PM</option>"
                + "<option>02:00 PM - 03:00 PM</option><option>03:00 PM - 04:00 PM</option>"
                + "</select></label>");
        out.println("<button type='submit'>Book OP Slip</button></form></section>");

        List<Appointment> copy;
        synchronized (appointments) { copy = new ArrayList<Appointment>(appointments); }
        out.println("<section class='panel'><h2>Recent Bookings (Demo)</h2>");
        if (copy.isEmpty()) out.println("<p>No appointments booked yet.</p>");
        else {
            out.println("<div class='table-wrap'><table><tr><th>Token</th><th>Patient</th><th>Department</th><th>Date</th><th>Slot</th></tr>");
            for (int i = copy.size() - 1; i >= 0 && i >= copy.size() - 10; i--) {
                Appointment a = copy.get(i);
                out.println("<tr><td>" + a.getToken() + "</td><td>" + esc(a.getPatientName())
                        + "</td><td>" + esc(a.getDepartment()) + "</td><td>" + a.getVisitDate()
                        + "</td><td>" + esc(a.getSlot()) + "</td></tr>");
            }
            out.println("</table></div>");
        }
        out.println("</section><p class='note'>Educational demo only. This website does not connect to a real hospital, verify doctor availability, reserve an actual queue position, or replace hospital confirmation. The demo stores bookings in memory and clears them when the server restarts. Do not enter real patient information.</p>");
        out.println("</main><footer>Hospital OP Advance Booking System</footer></body></html>");
    }

    private Appointment findByToken(String text) {
        if (text == null) return null;
        try {
            int token = Integer.parseInt(text);
            synchronized (appointments) {
                for (Appointment a : appointments) if (a.getToken() == token) return a;
            }
        } catch (NumberFormatException ignored) { }
        return null;
    }
    private String clean(String s) { return s == null ? "" : s.trim(); }
    private String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
