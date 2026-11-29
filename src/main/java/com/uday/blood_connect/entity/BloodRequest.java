package com.uday.blood_connect.entity;

import com.uday.blood_connect.enums.BloodGroup;
import com.uday.blood_connect.enums.OfferStatus;
import com.uday.blood_connect.enums.UrgencyLevel;
import com.uday.blood_connect.enums.RequestStatus;
import com.uday.blood_connect.exception.RequestAlreadyFulFilledException;
import com.uday.blood_connect.exception.UnauthorizedActionException;
import lombok.*;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blood_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BloodGroup bloodGroup;

    @Column(nullable = false)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UrgencyLevel urgencyLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(nullable = true)
    private String message;

    @Builder.Default
    @OneToMany(mappedBy = "bloodRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DonationOffer> donationOffers = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void verifyOwner(User user) {
        if (!this.getRequester().getId().equals(user.getId())) {
            throw new UnauthorizedActionException(
                    "You are not authorized to perform this action");
        }
    }

    public void cancelRequest() {
        ensureOpenStatus();
        this.setStatus(RequestStatus.CANCELLED);
        if (this.donationOffers != null) {
            this.donationOffers.forEach(o -> o.setStatus(OfferStatus.CANCELLED));
        }
    }

    public void ensureOpenStatus() {
        if (this.getStatus() != RequestStatus.OPEN) {
            throw new RequestAlreadyFulFilledException(
                    "Only open requests can be modified."
            );
        }
    }

    public void fulfillRequest() {
        ensureOpenStatus();
        this.setStatus(RequestStatus.FULFILLED);
    }
}
