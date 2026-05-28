package com.eventregistration.event_registration.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    @Async
    public void sendRegistrationConfirmation(String toEmail, String eventTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Registration Confirmed - " + eventTitle);
        message.setText("Your registration for " + eventTitle +
                " has been confirmed. See you there!");
        mailSender.send(message);
    }

    @Async
    public void sendWaitlistNotification(String toEmail, String eventTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Added to Waitlist - " + eventTitle);
        message.setText("You have been added to the waitlist for " + eventTitle +
                ". We will notify you if a spot opens up.");
        mailSender.send(message);
    }

    @Async
    public void sendWaitlistPromotionNotification(String toEmail, String eventTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("You're In! - " + eventTitle);
        message.setText("Great news! A spot has opened up and your registration for " +
                eventTitle + " is now confirmed!");
        mailSender.send(message);
    }

    @Async
    public void sendEventCancellationNotification(String toEmail, String eventTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Event Cancelled - " + eventTitle);
        message.setText("Unfortunately, " + eventTitle +
                " has been cancelled. You are eligible for a full refund.");
        mailSender.send(message);
    }

    @Async
    public void sendEventReminder(String toEmail, String eventTitle) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Reminder - " + eventTitle + " is tomorrow!");
        message.setText("Just a reminder that " + eventTitle +
                " is happening tomorrow. Don't forget your ticket!");
        mailSender.send(message);
    }
}
