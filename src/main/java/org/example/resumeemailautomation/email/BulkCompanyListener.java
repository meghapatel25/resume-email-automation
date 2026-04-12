package org.example.resumeemailautomation.email;

import org.example.resumeemailautomation.model.Company;

public interface BulkCompanyListener {
    void onSuccess(Company c, int sent, int total);
    void onFailure(Company c, Exception ex, int sent, int total);
    void onCompleted(int sent, int total);
}