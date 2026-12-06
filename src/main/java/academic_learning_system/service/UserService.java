
package academic_learning_system.service;

import academic_learning_system.entity.User;
import academic_learning_system.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    
    public User registerUser(User user) {

        // Check whether the email is already registered
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        // Hash the password
        String hashedPassword =
            passwordEncoder.encode(user.getPassword());

        user.setPassword(hashedPassword);

        // Save the user
        return userRepository.save(user);
    }

}
