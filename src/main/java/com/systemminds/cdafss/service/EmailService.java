package com.systemminds.cdafss.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.systemminds.cdafss.entity.GovernmentScheme;
import com.systemminds.cdafss.entity.Query;
import com.systemminds.cdafss.entity.QueryResponse;

@Service
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    public void sendQueryNotificationEmail(String expertEmail, Query query) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(expertEmail);
        message.setSubject("New Query from Farmer - " + query.getTitle());
        message.setText("A new query has been posted by " + query.getFarmer().getName() + 
                ":\n\n" + query.getDescription() + 
                "\n\nPlease log in to the system to respond.");
        
        mailSender.send(message);
    }
    
    public void sendResponseNotificationEmail(String farmerEmail, Query query, QueryResponse response) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(farmerEmail);
        message.setSubject("Response to Your Query - " + query.getTitle());
        message.setText("You have received a response from " + response.getExpert().getName() + 
                ":\n\n" + response.getContent() + 
                "\n\nPlease log in to the system to view the complete response.");
        
        mailSender.send(message);
    }
    
    public void sendSolutionNotificationEmail(String farmerEmail, Query query, QueryResponse solution) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(farmerEmail);
        message.setSubject("Solution Provided for Your Query - " + query.getTitle());
        message.setText("A solution has been provided by " + solution.getExpert().getName() + 
                ":\n\n" + solution.getContent() + 
                "\n\nPlease log in to the system to view the complete solution.");
        
        mailSender.send(message);
    }
    
    public void sendSchemeNotificationEmail(String farmerEmail, GovernmentScheme scheme) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(farmerEmail);
        message.setSubject("New Government Scheme - " + scheme.getName());
        message.setText("A new government scheme is now available:\n\n" + 
                "Scheme: " + scheme.getName() + 
                "\nDescription: " + scheme.getDescription() + 
                "\nEligibility: " + scheme.getEligibilityCriteria() + 
                "\nBenefits: " + scheme.getBenefits() + 
                "\n\nPlease log in to the system for more details.");
        
        mailSender.send(message);
    }
    
    public void sendDiseaseAlertEmail(String farmerEmail, String diseaseName, String affectedArea) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(farmerEmail);
        message.setSubject("Disease Alert - " + diseaseName);
        message.setText("Disease Alert!\n\n" + 
                "Disease: " + diseaseName + 
                "\nAffected Area: " + affectedArea + 
                "\n\nPlease take necessary precautions and consult with experts if needed.");
        
        mailSender.send(message);
    }
    
    public void sendWeatherAlertEmail(String farmerEmail, String weatherCondition, String affectedArea) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(farmerEmail);
        message.setSubject("Weather Alert - " + weatherCondition);
        message.setText("Weather Alert!\n\n" + 
                "Condition: " + weatherCondition + 
                "\nAffected Area: " + affectedArea + 
                "\n\nPlease take necessary precautions for your crops.");
        
        mailSender.send(message);
    }
}
