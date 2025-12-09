package com.branch.messaging.config;

import com.branch.messaging.entity.CannedMessage;
import com.branch.messaging.repository.CannedMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private CannedMessageRepository cannedMessageRepository;
    
    @Override
    public void run(String... args) {
        if (cannedMessageRepository.count() == 0) {
            // Initialize default canned messages
            CannedMessage msg1 = new CannedMessage();
            msg1.setTitle("Loan Approval Status");
            msg1.setContent("Thank you for your inquiry. Your loan application is currently under review. We will notify you once a decision has been made.");
            msg1.setCategory("Loan Status");
            cannedMessageRepository.save(msg1);
            
            CannedMessage msg2 = new CannedMessage();
            msg2.setTitle("Disbursement Timeline");
            msg2.setContent("Once your loan is approved, disbursement typically occurs within 24-48 hours. You will receive a confirmation message once the funds are transferred.");
            msg2.setCategory("Disbursement");
            cannedMessageRepository.save(msg2);
            
            CannedMessage msg3 = new CannedMessage();
            msg3.setTitle("Payment Instructions");
            msg3.setContent("You can make payments through M-Pesa. Use the Paybill number 123456 and your account number. Payment is due on the date specified in your loan agreement.");
            msg3.setCategory("Payment");
            cannedMessageRepository.save(msg3);
            
            CannedMessage msg4 = new CannedMessage();
            msg4.setTitle("Batch Number Request");
            msg4.setContent("Your clearance batch number will be provided within 72 hours after loan clearance. We will send it via SMS to your registered number.");
            msg4.setCategory("Clearance");
            cannedMessageRepository.save(msg4);
            
            CannedMessage msg5 = new CannedMessage();
            msg5.setTitle("Account Update");
            msg5.setContent("To update your account information, please log in to the Branch app and navigate to Settings > Profile. You can update your phone number, email, and other details there.");
            msg5.setCategory("Account");
            cannedMessageRepository.save(msg5);
            
            CannedMessage msg6 = new CannedMessage();
            msg6.setTitle("Application Rejection");
            msg6.setContent("We understand your concern. Loan applications are evaluated based on various factors. If you believe there's an error, please contact our support team for a review.");
            msg6.setCategory("Rejection");
            cannedMessageRepository.save(msg6);
        }
    }
}

