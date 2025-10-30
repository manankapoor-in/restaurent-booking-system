package com.manan.tablemate.service;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.manan.tablemate.entity.Reservation;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Service 
public class MailService {
	@Autowired
  private JavaMailSender mailSender;

  @Autowired
  private TemplateEngine templateEngine;

  @Value("${app.contact.to:support@tablemate.in}")
  private String supportEmail;

  @Value("${app.baseUrl:http://localhost:8080}")
  private String baseUrl;

  public void sendContactMessage(String name, String fromEmail, String subject, String message) {
	    try {
	        // Send to support
	        MimeMessage mime = mailSender.createMimeMessage();
	        MimeMessageHelper helper = new MimeMessageHelper(mime, "utf-8");
	        String html = "<p>You have received a new contact request from <strong>" + escape(name) + "</strong> (" + escape(fromEmail) + ").</p>"
	                + "<p><strong>Subject:</strong> " + escape(subject) + "</p>"
	                + "<p><strong>Message:</strong><br/>" + nl2br(escape(message)) + "</p>";
	        helper.setText(html, true);
	        helper.setTo(supportEmail);
	        helper.setSubject("[TableMate] New contact request: " + (subject == null || subject.isEmpty() ? "(no subject)" : subject));
	        helper.setFrom(new InternetAddress(supportEmail, "TableMate Support"));
	        mailSender.send(mime);

	        // Acknowledgment to user (with fancy UI email)
	        MimeMessage ack = mailSender.createMimeMessage();
	        MimeMessageHelper ackHelper = new MimeMessageHelper(ack, "utf-8");
	        Context context = new Context();
	        context.setVariable("name", name);
	        context.setVariable("message", message);
	        String ackHtml = templateEngine.process("email/contact-ack", context); // see next step for template
	        ackHelper.setText(ackHtml, true);
	        ackHelper.setTo(fromEmail);
	        ackHelper.setSubject("[TableMate] We've received your message");
	        ackHelper.setFrom(new InternetAddress(supportEmail, "TableMate Support"));
	        mailSender.send(ack);

	    } catch (Exception ex) {
	        System.err.println("Failed to send contact emails: " + ex.getMessage());
	    }
	}


  private static String escape(String s) {
    if (s == null) return "";
    return s.replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
  }

  private static String nl2br(String s) {
    return s == null ? "" : s.replaceAll("\\r?\\n", "<br/>");
  }

  public void sendBookingConfirmation(Reservation reservation) {
    try {
      Context context = new Context();
      context.setVariable("name", reservation.getCustomerName());
      context.setVariable("email", reservation.getCustomerEmail());
      context.setVariable("date", reservation.getDate().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
      context.setVariable("time", reservation.getTime().format(DateTimeFormatter.ofPattern("h:mm a")));
      context.setVariable("partySize", reservation.getPartySize());
      context.setVariable("tableName", reservation.getTableRef().getCode());
      context.setVariable("bookingRef", UUID.randomUUID().toString().substring(0, 8).toUpperCase());
      context.setVariable("manageUrl", baseUrl + "/reservations/" + reservation.getId());

      String html = templateEngine.process("email/booking-confirmation", context);

      MimeMessage mime = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(mime, "utf-8");
      helper.setText(html, true);
      helper.setTo(reservation.getCustomerEmail());
      helper.setSubject("Your TableMate Reservation Confirmation");
      helper.setFrom(new InternetAddress(supportEmail, "TableMate Support"));

      mailSender.send(mime);

    } catch (Exception ex) {
      System.err.println("Failed to send booking confirmation email: " + ex.getMessage());
    }
  }
}
