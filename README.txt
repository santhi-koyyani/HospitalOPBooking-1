HOSPITAL OP ADVANCE BOOKING SYSTEM

Purpose:
Patients can enter basic demo details, select a department, doctor name,
visit date and time slot, and generate a printable OP appointment slip.

Technology:
Java 8+, Java Servlet 4, Maven, HTML, CSS, Apache Tomcat 9.

Build:
1. Extract this ZIP.
2. Open terminal in the HospitalOPBooking folder.
3. Run: mvn clean package
4. Copy target/HospitalOPBooking.war to Tomcat 9 webapps folder.
5. Start Tomcat and open:
   http://localhost:8080/HospitalOPBooking/

Important limitations:
This is an educational demonstration only. It does not connect to any real
hospital or confirm real doctor availability or queue position. The booking
list is stored in memory and is cleared after a server restart. Do not use
real patient data. A real deployment needs hospital integration, secure
authentication, persistent protected storage, privacy controls and staff
confirmation. Emergency patients should follow the hospital's emergency
process rather than relying on an online appointment.
