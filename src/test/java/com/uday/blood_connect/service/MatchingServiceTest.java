package com.uday.blood_connect.service;

import com.uday.blood_connect.entity.BloodRequest;
import com.uday.blood_connect.entity.User;
import com.uday.blood_connect.enums.*;
import com.uday.blood_connect.exception.ResourceNotFoundException;
import com.uday.blood_connect.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MatchingServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MatchingService matchingService;

    @Test
    void findMatchingUsers_WhenMatchesExist_ShouldSaveOffers() {
        User requester = createValidUser();
        requester.setId(1L);
        User matchUser = createValidUser();
        matchUser.setId(2L);
        matchUser.setEmail("raju@gmail.com");
        matchUser.setFullName("Raju");

        BloodRequest request = createValidBloodRequest(requester);
        request.setId(1L);

        when(userRepository.findByBloodGroupAndCityIgnoreCaseAndIsAvailable(request.getBloodGroup(), request.getCity(), true))
                .thenReturn(List.of(requester, matchUser));

        int matchingUsers = matchingService.findMatchingUsers(request, requester);
        assertEquals(1, matchingUsers);
        verify(userRepository, times(1))
                .findByBloodGroupAndCityIgnoreCaseAndIsAvailable(request.getBloodGroup(), request.getCity(), true);
    }

    @Test
    void findMatchingUsers_WhenNoMatchesExist_ShouldThrowExceptionAndNotSaveOffers() {
        User requester = createValidUser();
        requester.setId(1L);

        BloodRequest request = createValidBloodRequest(requester);
        request.setId(1L);

        when(userRepository.findByBloodGroupAndCityIgnoreCaseAndIsAvailable(request.getBloodGroup(), request.getCity(), true))
                .thenReturn(List.of(requester));

        assertThrows(ResourceNotFoundException.class, () -> matchingService.findMatchingUsers(request, requester));
        verify(userRepository, times(1))
                .findByBloodGroupAndCityIgnoreCaseAndIsAvailable(request.getBloodGroup(), request.getCity(), true);
    }

    private User createValidUser() {
        return User.builder()
                .fullName("Uday Kumar")
                .email("uday@gmail.com")
                .password("000000")
                .age(25)
                .phone("9876543210")
                .bloodGroup(BloodGroup.O_POS)
                .city("Bengaluru")
                .address("Maruti Nagar, Madiwala")
                .accountType(AccountType.INDIVIDUAL)
                .role(Role.USER)
                .isAvailable(true)
                .isActive(true)
                .build();
    }

    private BloodRequest createValidBloodRequest(User requester) {
        return BloodRequest.builder()
                .requester(requester)
                .bloodGroup(BloodGroup.A_POS)
                .city("Bengaluru")
                .urgencyLevel(UrgencyLevel.NORMAL)
                .status(RequestStatus.OPEN)
                .message("Urgent requirement for surgery")
                .build();
    }
}
