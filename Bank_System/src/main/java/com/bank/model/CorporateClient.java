package com.bank.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "corporate_clients")
@PrimaryKeyJoinColumn(name = "client_id")
public class CorporateClient extends Client {

    @NotBlank(message = "Company name is required")
    @Column(name = "company_name", nullable = false)
    private String companyName;

    @NotBlank(message = "EIK is required")
    @Pattern(regexp = "^[0-9]{9,13}$", message = "EIK must be between 9 and 13 digits")
    @Column(unique = true, nullable = false)
    private String eik;

    @NotBlank(message = "Representative first name is required")
    @Column(name = "representative_first_name", nullable = false)
    private String representativeFirstName;

    @NotBlank(message = "Representative last name is required")
    @Column(name = "representative_last_name", nullable = false)
    private String representativeLastName;

    public CorporateClient() {}

    public CorporateClient(String companyName, String eik, String representativeFirstName, String representativeLastName) {
        super(companyName);
        this.companyName = companyName;
        this.eik = eik;
        this.representativeFirstName = representativeFirstName;
        this.representativeLastName = representativeLastName;
    }

    // Getters and Setters
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getEik() { return eik; }
    public void setEik(String eik) { this.eik = eik; }

    public String getRepresentativeFirstName() { return representativeFirstName; }
    public void setRepresentativeFirstName(String representativeFirstName) { this.representativeFirstName = representativeFirstName; }

    public String getRepresentativeLastName() { return representativeLastName; }
    public void setRepresentativeLastName(String representativeLastName) { this.representativeLastName = representativeLastName; }
}