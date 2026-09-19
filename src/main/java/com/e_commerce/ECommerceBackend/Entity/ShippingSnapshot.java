package com.e_commerce.ECommerceBackend.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingSnapshot {

    @Column(name = "recipient_name")
    private String recipientName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "line1")
    private String line1;

    @Column(name = "line2")
    private String line2;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "country")
    private String country;

    @Override
    public String toString() {
        StringBuilder address = new StringBuilder();

        if (line1 != null && !line1.isBlank()) {
            address.append(line1);
        }

        if (line2 != null && !line2.isBlank()) {
            address.append(", ").append(line2);
        }

        if (city != null && !city.isBlank()) {
            address.append(", ").append(city);
        }

        if (state != null && !state.isBlank()) {
            address.append(", ").append(state);
        }

        if (postalCode != null && !postalCode.isBlank()) {
            address.append(" - ").append(postalCode);
        }

        if (country != null && !country.isBlank()) {
            address.append(", ").append(country);
        }

        return address.toString();
    }
}