package bg.tuvarna.devicebackend.service;

import bg.tuvarna.devicebackend.controllers.exceptions.CustomException;
import bg.tuvarna.devicebackend.models.dtos.UserCreateVO;
import bg.tuvarna.devicebackend.models.entities.User;
import bg.tuvarna.devicebackend.repositories.UserRepository;
import bg.tuvarna.devicebackend.services.DeviceService;
import bg.tuvarna.devicebackend.services.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;

@SpringBootTest
@ActiveProfiles("test")
public class UserServiceTests {
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private PasswordEncoder passwordEncoder;
    @MockBean
    private DeviceService deviceService;
    @Autowired
    private UserService userService;

//    @Test
//    public void registerUserShouldThrowPhoneExistsException() {
//        UserCreateVO userCreateVO = new UserCreateVO(
//                "Ivan",
//                "123",
//                "Email",
//                "+123",
//                "adress",
//                LocalDate.now(),
//                "123451"
//        );
//
//        when(userRepository.getByPhone("+123")).thenReturn(new User());
//
//        CustomException ex = assertThrows(
//                CustomException.class,
//                ()-> userService.register(userCreateVO)
//        );
//
//        assertEquals("Phone already taken", ex.getMessage());
//    }
//
//    @Test
//    public void registerUserShouldThrowEmailExistsException() {
//        UserCreateVO userCreateVO = new UserCreateVO(
//                "Ivan",
//                "123",
//                "Email",
//                "+123",
//                "adress",
//                LocalDate.now(),
//                "123451"
//        );
//
//        when(userRepository.getByEmail("Email")).thenReturn(new User());
//
//        CustomException ex = assertThrows(
//                CustomException.class,
//                ()-> userService.register(userCreateVO)
//        );
//
//        assertEquals("Email already taken", ex.getMessage());
//    }

    @Test
    public void testRegisterUserSuccessfully() {
        UserCreateVO userCreateVO = new UserCreateVO(
                "Ivan",
                "password123",
                "ivan@abv.bg",
                "+359888000000",
                "Varna",
                LocalDate.of(1999, 5, 10),
                "987654"
        );

        when(userRepository.getByPhone("+359888000000")).thenReturn(null);
        when(userRepository.getByEmail("ivan@abv.bg")).thenReturn(null);
        when(passwordEncoder.encode("password123")).thenReturn("hashed_pwd");

        when(userRepository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        userService.register(userCreateVO);

        verify(userRepository, times(1)).saveAndFlush(any(User.class));
    }

    @Test
    public void testRegisterUserWithExistingEmail() {
        UserCreateVO userCreateVO = new UserCreateVO(
                "Maria",
                "pass123",
                "maria@abv.bg",
                "+359888777777",
                "Sofia",
                LocalDate.of(2000, 1, 1),
                "999999"
        );

        when(userRepository.getByPhone("+359888777777")).thenReturn(null);
        when(userRepository.getByEmail("maria@abv.bg")).thenReturn(new User());

        CustomException ex = assertThrows(
                CustomException.class,
                () -> userService.register(userCreateVO)
        );

        assertEquals("Email already taken", ex.getMessage());
    }

    @Test
    public void testGetUserByPhone() {
        String phone = "+359888555555";
        User user = User.builder()
                .fullName("Petar Petrov")
                .email("petar@abv.bg")
                .phone(phone)
                .build();

        when(userRepository.findByEmailOrPhone(phone)).thenReturn(java.util.Optional.of(user));

        User foundUser = userService.getUserByUsername(phone);

        assertEquals("Petar Petrov", foundUser.getFullName());
        assertEquals("petar@abv.bg", foundUser.getEmail());
        assertEquals(phone, foundUser.getPhone());
    }

    @Test
    public void testRegisterDeviceAlreadyExists() {
        UserCreateVO userCreateVO = new UserCreateVO(
                "Stefan",
                "pass123",
                "stefan@abv.bg",
                "+359888111222",
                "Burgas",
                LocalDate.of(2022, 5, 20),
                "DEVICE123"
        );

        when(userRepository.getByPhone("+359888111222")).thenReturn(null);
        when(userRepository.getByEmail("stefan@abv.bg")).thenReturn(null);
        when(passwordEncoder.encode("pass123")).thenReturn("encoded_pass");

        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        doThrow(new CustomException("Device already exists", null))
                .when(deviceService).alreadyExist("DEVICE123");

        CustomException ex = assertThrows(
                CustomException.class,
                () -> userService.register(userCreateVO)
        );

        verify(userRepository, times(1)).delete(any(User.class));
        assertEquals("Device already exists", ex.getMessage());
    }

}
