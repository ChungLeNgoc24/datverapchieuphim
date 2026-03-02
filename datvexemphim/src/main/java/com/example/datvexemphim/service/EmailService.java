package com.example.datvexemphim.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendTicketConfirmation(String toEmail, String ticketId, String movieName, String seats) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@movieticket.com");
        message.setTo(toEmail);
        message.setSubject("Xác nhận đặt vé thành công - " + movieName);
        message.setText("Chào bạn,\n\n" +
                "Chúc mừng bạn đã đặt vé thành công!\n" +
                "Mã vé: " + ticketId + "\n" +
                "Phim: " + movieName + "\n" +
                "Ghế: " + seats + "\n\n" +
                "Chúc bạn xem phim vui vẻ!");

        mailSender.send(message);
    }
}