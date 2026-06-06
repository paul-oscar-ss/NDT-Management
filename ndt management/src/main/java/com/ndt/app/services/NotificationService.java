package com.ndt.app.services;

import com.ndt.app.models.Addendum;
import com.ndt.app.models.NdtReport;
import com.ndt.app.models.NdtRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendReportApprovalNotification(NdtReport report) {
        NdtRequest request = report.getRequest();
        String toEmail = request.getIndenterDivisionHeadMailId();
        String ccEmails = report.getCcRouting();

        String subject = "NDT Inspection Report Approved - Reference: " + report.getReportNo();
        String body = String.format(
                "Dear %s,\n\n" +
                "The NDT inspection report for your request has been reviewed and approved.\n\n" +
                "Report Details:\n" +
                "- Report Reference Serial Number: %s\n" +
                "- Project Name: %s\n" +
                "- Component Name: %s\n" +
                "- Inspection Stage: %s\n" +
                "- Approved By: %s\n\n" +
                "You can log in to the portal to download the official Word/PDF layout document.\n\n" +
                "Best Regards,\n" +
                "NDT Testing Center",
                request.getIndenterName(),
                report.getReportNo(),
                request.getProjectName(),
                request.getComponentName(),
                request.getStageOfInspection(),
                report.getApprovedByName()
        );

        sendEmail(toEmail, ccEmails, subject, body);
    }

    public void sendAddendumReleaseNotification(Addendum addendum) {
        NdtReport report = addendum.getReport();
        NdtRequest request = report.getRequest();
        String toEmail = request.getIndenterDivisionHeadMailId();
        String ccEmails = report.getCcRouting();

        String subject = "NDT Inspection Report Addendum Released - Reference: " + report.getReportNo();
        String body = String.format(
                "Dear %s,\n\n" +
                "An official addendum has been released and consolidated into your approved NDT inspection report.\n\n" +
                "Report Details:\n" +
                "- Report Reference Serial Number: %s\n" +
                "- Project Name: %s\n" +
                "- Component Name: %s\n" +
                "- Addendum Content Preview: %s\n\n" +
                "This addendum automatically supersedes historic file streams and has been consolidated into the final report layout.\n\n" +
                "Best Regards,\n" +
                "NDT Testing Center",
                request.getIndenterName(),
                report.getReportNo(),
                request.getProjectName(),
                request.getComponentName(),
                addendum.getContent()
        );

        sendEmail(toEmail, ccEmails, subject, body);
    }

    private void sendEmail(String toEmail, String ccEmails, String subject, String body) {
        logger.info("Preparing to send email notification to: {}", toEmail);
        logger.info("CC list: {}", ccEmails);
        logger.info("Subject: {}", subject);

        if (toEmail == null || toEmail.trim().isEmpty()) {
            logger.warn("Indenter Division Head email is empty. Skipping notification dispatch.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            
            if (ccEmails != null && !ccEmails.trim().isEmpty()) {
                String[] ccArray = ccEmails.split("[,;]");
                for (int i = 0; i < ccArray.length; i++) {
                    ccArray[i] = ccArray[i].trim();
                }
                message.setCc(ccArray);
            }
            
            message.setSubject(subject);
            message.setText(body);

            if (mailSender != null) {
                mailSender.send(message);
                logger.info("Email notification successfully sent.");
            } else {
                logger.warn("JavaMailSender bean not configured. Email logged to console instead.");
            }
        } catch (Exception e) {
            logger.error("Error occurred while dispatching email notification", e);
        }
    }
}
