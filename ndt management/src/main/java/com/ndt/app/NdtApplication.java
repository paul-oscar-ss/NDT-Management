package com.ndt.app;

import com.ndt.app.models.DropdownOption;
import com.ndt.app.models.Role;
import com.ndt.app.models.User;
import com.ndt.app.repositories.DropdownOptionRepository;
import com.ndt.app.repositories.RoleRepository;
import com.ndt.app.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Set;

@SpringBootApplication
public class NdtApplication {

    public static void main(String[] args) {
        SpringApplication.run(NdtApplication.class, args);
    }

    @Bean
    public CommandLineRunner databaseSeeder(
            UserRepository userRepository,
            RoleRepository roleRepository,
            DropdownOptionRepository dropdownOptionRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Seed Roles
            if (roleRepository.count() == 0) {
                roleRepository.save(new Role("ROLE_REQUESTER"));
                roleRepository.save(new Role("ROLE_TESTER"));
                roleRepository.save(new Role("ROLE_WRITER"));
                roleRepository.save(new Role("ROLE_FACILITY"));
                roleRepository.save(new Role("ROLE_APPROVER"));
                roleRepository.save(new Role("ROLE_ADMIN"));
            }

            // 2. Seed Users
            if (userRepository.count() == 0) {
                Role requesterRole = roleRepository.findByName("ROLE_REQUESTER").orElse(null);
                Role testerRole = roleRepository.findByName("ROLE_TESTER").orElse(null);
                Role writerRole = roleRepository.findByName("ROLE_WRITER").orElse(null);
                Role facilityRole = roleRepository.findByName("ROLE_FACILITY").orElse(null);
                Role approverRole = roleRepository.findByName("ROLE_APPROVER").orElse(null);
                Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElse(null);

                // Requester
                User requester = new User("requester", passwordEncoder.encode("password"), 
                        "John Doe", "Space Structures Division", "Scientist 'C'", "indenter@agency.gov");
                requester.setRoles(Set.of(requesterRole));
                userRepository.save(requester);

                // Tester
                User tester = new User("tester", passwordEncoder.encode("password"), 
                        "Sarah Connor", "Quality Assurance Lab", "Engineer-SD", "tester@agency.gov");
                tester.setRoles(Set.of(testerRole));
                userRepository.save(tester);

                // Writer
                User writer = new User("writer", passwordEncoder.encode("password"), 
                        "Bruce Banner", "NDT Reporting Desk", "Technical Officer-C", "writer@agency.gov");
                writer.setRoles(Set.of(writerRole));
                userRepository.save(writer);

                // Facility
                User facility = new User("facility", passwordEncoder.encode("password"), 
                        "Tony Stark", "NDT Evaluation Facility", "Head, NDT Division", "facility-head@agency.gov");
                facility.setRoles(Set.of(facilityRole));
                userRepository.save(facility);

                // Approver
                User approver = new User("approver", passwordEncoder.encode("password"), 
                        "Stephen Rogers", "Mission Hardware Acceptance Committee", "Director, QA", "director-qa@agency.gov");
                approver.setRoles(Set.of(approverRole));
                userRepository.save(approver);

                // Admin
                User admin = new User("admin", passwordEncoder.encode("password"), 
                        "Administrator", "Systems Administration", "System Administrator", "admin@agency.gov");
                admin.setRoles(Set.of(adminRole));
                userRepository.save(admin);
            }

            // 3. Seed Cascading Dropdown Options
            if (dropdownOptionRepository.count() == 0) {
                // Components
                dropdownOptionRepository.save(new DropdownOption("COMPONENT", "Polyimide Pipes", null));
                dropdownOptionRepository.save(new DropdownOption("COMPONENT", "Carbon Fiber Shell", null));
                dropdownOptionRepository.save(new DropdownOption("COMPONENT", "Solid Rocket Booster Segment", null));
                dropdownOptionRepository.save(new DropdownOption("COMPONENT", "Composite Core Panel", null));

                // Items for Polyimide Pipes
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "Polyimide Pipe - Spec DN50 (Profile: Single-Walled)", "Polyimide Pipes"));
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "Polyimide Pipe - Spec DN100 (Profile: Double-Walled)", "Polyimide Pipes"));
                
                // Inspection Stages for Polyimide Pipes
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Post-Filament Winding Inspection", "Polyimide Pipes"));
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Hydrostatic Verification Inspection", "Polyimide Pipes"));

                // Items for Carbon Fiber Shell
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "CFRP Nose Cone Shell", "Carbon Fiber Shell"));
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "CFRP Payload Fairing panel", "Carbon Fiber Shell"));

                // Inspection Stages for Carbon Fiber Shell
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Post-Molding Shearography Scan", "Carbon Fiber Shell"));
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Acoustic Emission Stress Stage", "Carbon Fiber Shell"));

                // Items for Solid Rocket Booster Segment
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "SRB Segment Propellant Interface", "Solid Rocket Booster Segment"));
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "SRB Metal Casing weld line", "Solid Rocket Booster Segment"));

                // Inspection Stages for Solid Rocket Booster Segment
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Post-Casting Interface Scan", "Solid Rocket Booster Segment"));
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "X-Ray Weld Inspection Stage", "Solid Rocket Booster Segment"));

                // Items for Composite Core Panel
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "Honeycomb Sandwich Core panel A", "Composite Core Panel"));
                dropdownOptionRepository.save(new DropdownOption("ITEM_NAME", "Honeycomb Sandwich Core panel B", "Composite Core Panel"));

                // Inspection Stages for Composite Core Panel
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Ultrasonic Pitch-Catch Scan", "Composite Core Panel"));
                dropdownOptionRepository.save(new DropdownOption("INSPECTION_STAGE", "Thermographic Flash Stage", "Composite Core Panel"));
            }
        };
    }
}
