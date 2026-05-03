package com.bank.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ClientRequestDTO {

    // For Individual Client
    private String clientType; // "INDIVIDUAL" or "CORPORATE"

    @NotBlank(message = "First name is required for individual client")
    private String firstName;

    @NotBlank(message = "Last name is required for individual client")
    private String lastName;

    @Pattern(regexp = "^[0-9]{10}$", message = "EGN must be exactly 10 digits")
    private String egn;

    // For Corporate Client
    @NotBlank(message = "Company name is required for corporate client")
    private String companyName;

    @Pattern(regexp = "^[0-9]{9,13}$", message = "EIK must be between 9 and 13 digits")
    private String eik;

    private String representativeFirstName;
    private String representativeLastName;

    // Getters and Setters
    public String getClientType() { return clientType; }
    public void setClientType(String clientType) { this.clientType = clientType; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEgn() { return egn; }
    public void setEgn(String egn) { this.egn = egn; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getEik() { return eik; }
    public void setEik(String eik) { this.eik = eik; }

    public String getRepresentativeFirstName() { return representativeFirstName; }
    public void setRepresentativeFirstName(String representativeFirstName) { this.representativeFirstName = representativeFirstName; }

    public String getRepresentativeLastName() { return representativeLastName; }
    public void setRepresentativeLastName(String representativeLastName) { this.representativeLastName = representativeLastName; }
}