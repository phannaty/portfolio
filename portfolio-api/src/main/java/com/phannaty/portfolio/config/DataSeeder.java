package com.phannaty.portfolio.config;

import com.phannaty.portfolio.model.AdminUser;
import com.phannaty.portfolio.model.Experience;
import com.phannaty.portfolio.model.Project;
import com.phannaty.portfolio.model.SkillCategory;
import com.phannaty.portfolio.repository.AdminUserRepository;
import com.phannaty.portfolio.repository.ExperienceRepository;
import com.phannaty.portfolio.repository.ProjectRepository;
import com.phannaty.portfolio.repository.SkillCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

/**
 * Idempotent data seeder — safe to run on every startup.
 *
 * Now that Flyway manages the schema, the seeder only inserts data
 * if the tables are empty. This means:
 *   - Dev (H2): tables are always empty on restart → seeds every time
 *   - Prod (MySQL): tables have data → seeder skips → production data preserved
 *
 * Laravel equivalent:
 *   if (Experience::count() === 0) { // seed }
 *   or: Experience::firstOrCreate([...])
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final ExperienceRepository experienceRepository;
    private final ProjectRepository projectRepository;
    private final SkillCategoryRepository skillCategoryRepository;
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    // Comes from the ADMIN_PASSWORD env var. Blank in dev = a random one is generated.
    @Value("${admin.seed-password:}")
    private String adminSeedPassword;

    @Override
    public void run(ApplicationArguments args) {
        // Runs even when the content is already seeded, so changing
        // ADMIN_PASSWORD and restarting is enough to rotate the password.
        syncAdminUser();

        // Guard: skip if data already exists (production safety)
        // Laravel equivalent: if (Model::count() === 0)
        if (experienceRepository.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        seedExperiences();
        seedProjects();
        seedSkills();
        log.info("Database seeded successfully.");
    }

    /**
     * Creates the admin user, or updates its password when ADMIN_PASSWORD changed.
     * BCrypt hashes the password — plain text is never stored.
     */
    private void syncAdminUser() {
        AdminUser admin = adminUserRepository.findByUsername("admin").orElse(null);

        if (admin == null) {
            String password = adminSeedPassword;
            if (password.isBlank()) {
                password = randomPassword();
                log.warn("ADMIN_PASSWORD is not set. Generated a password for user 'admin': {}", password);
            }
            adminUserRepository.save(AdminUser.builder()
                    .username("admin")
                    .password(passwordEncoder.encode(password))
                    .build());
            log.info("Admin user created.");
        } else if (!adminSeedPassword.isBlank()
                && !passwordEncoder.matches(adminSeedPassword, admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(adminSeedPassword));
            adminUserRepository.save(admin);
            log.info("Admin password updated from ADMIN_PASSWORD.");
        }
    }

    private static String randomPassword() {
        byte[] bytes = new byte[18];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void seedExperiences() {
        experienceRepository.saveAll(List.of(

            Experience.builder()
                .company("HH Bank (Cambodia) Plc.")
                .role("Web Development Manager")
                .periodStart("September 2022")
                .periodEnd("August 2026")
                .current(false)
                .sortOrder(1)
                .responsibilities(List.of(
                    "Led the UX/UI and development of secure, scalable applications across web and mobile platforms to support both internal operations and customer-facing banking services.",
                    "Architected and developed the HH BANK Staff Portal, modernizing internal workflows with a comprehensive e-leave system and seamless inter-departmental communication tools.",
                    "Spearheaded the technical roadmap for the Staff Portal, orchestrating the rollout of critical security and usability features, including 2-Factor Authentication (2FA) and comprehensive UI enhancements.",
                    "Served as a critical recovery team member during BCP activations, ensuring uninterrupted operational resilience and rapid system recovery for core banking functions.",
                    "Integrated core banking APIs to facilitate real-time account and transaction data synchronization across all internal and external digital applications.",
                    "Implemented precise Role-Based Access Control (RBAC) across departmental portals, streamlining HR applicant tracking and automating Treasury exchange rate updates using the NBC format.",
                    "Built cross-platform internal mobile tools using Flutter, integrating secure authentication for seamless data sync with core systems for staff on the go.",
                    "Created a ticketing system for the contact center to efficiently manage and resolve customer issues."
                ))
                .build(),

            Experience.builder()
                .company("MW Metropolitan International Brands Co., Ltd")
                .role("Senior Web Developer")
                .periodStart("August 2016")
                .periodEnd("September 2022")
                .current(false)
                .sortOrder(2)
                .responsibilities(List.of(
                    "Maintained and developed full-stack web applications, ensuring scalable architecture and responsive user interfaces to support corporate operations across multiple brands.",
                    "Developed and maintained e-commerce platforms including Larue Cambodia, handling server management, bug fixing, performance optimization, and new feature development using Laravel and related technologies.",
                    "Built and maintained front-end and back-end web architecture, including custom OpenCart e-commerce platforms and Laravel / CodeIgniter websites.",
                    "Engineered core enterprise management systems, including POS, Accounting, Helpdesk, and Inventory tracking platforms.",
                    "Managed cloud infrastructure on AWS and DigitalOcean, and configured Synology servers for local and remote web hosting.",
                    "Configured and maintained corporate mail servers for 500+ users, handling troubleshooting, delivery monitoring, and system optimization."
                ))
                .build()
        ));
    }

    private void seedProjects() {
        projectRepository.saveAll(List.of(

            Project.builder()
                .name("Serei POS")
                .url("pos.serei.me")
                .role("Founder & Sole Developer")
                .period("2026 – Present")
                .sortOrder(1)
                .stack(List.of("Laravel 13", "Vue 3", "Inertia.js", "MySQL", "ABA Payway", "Twilio SMS", "Telegram Bot API", "Multi-tenant"))
                .highlights(List.of(
                    "Multi-tenant SaaS POS platform with 12 integrated modules: point-of-sale, appointment scheduling, CRM, inventory, staff management, cash register, expense tracking, analytics, RFM customer segmentation, bulk promotions, push notifications, and admin panel.",
                    "Integrated ABA Payway QR payment (Cambodia's dominant network) with HMAC-verified callbacks; Twilio SMS and Telegram Bot API for real-time transaction alerts across all merchant accounts.",
                    "Built RFM customer segmentation that automatically classifies customers as Champions, Loyal, At-Risk, or Dormant — enabling targeted one-click bulk promotions per segment via email or SMS.",
                    "Multi-tenant architecture scoped by vendor_id with subscription-enforcement middleware; supports role-based access (owner / manager / cashier) across single or multi-location businesses.",
                    "Targeting ~85,000 service SMEs in Cambodia (car washes, salons, auto shops, cafés) where Square and Lightspeed lack ABA Payway support and local-language pricing.",
                    "Sole owner of all operations: product roadmap, merchant onboarding, customer support, Linux/Nginx deployment, uptime monitoring, and release management. Currently raising $30K–$50K seed."
                ))
                .build(),

            Project.builder()
                .name("HH Bank Staff Portal")
                .url(null)
                .role("Architect & Lead Developer")
                .period("2022 – August 2026")
                .sortOrder(2)
                .stack(List.of("Laravel", "Vue.js", "Inertia.js", "Core Banking APIs", "2FA / RBAC"))
                .highlights(List.of(
                    "Architected and developed the bank-wide Staff Portal, modernizing internal workflows with a comprehensive e-leave system and inter-departmental communication tools.",
                    "Rolled out critical security and usability features, including 2-Factor Authentication (2FA) and comprehensive UI enhancements.",
                    "Integrated core banking APIs for real-time account and transaction data synchronization across internal and external digital applications.",
                    "Implemented precise Role-Based Access Control (RBAC) across departmental portals, streamlining HR applicant tracking and automating Treasury exchange rate updates using the NBC format.",
                    "Created a contact-center ticketing system to efficiently manage and resolve customer issues."
                ))
                .build(),

            Project.builder()
                .name("HH Bank Website")
                .url("hhbank.com.kh")
                .role("Architect & Lead Developer")
                .period("2022 – August 2026")
                .sortOrder(3)
                .stack(List.of("Laravel", "Vue.js", "Inertia.js", "Multi-Portal CMS"))
                .highlights(List.of(
                    "Designed and built HH Bank's official public website from the ground up — full ownership of architecture, UI/UX, and delivery, built with my own UI/UX design from scratch.",
                    "Built dedicated department portals so each team could independently publish and update their own section: Treasury (daily exchange rate updates in NBC format), Operations (special/flagged account number management), HR (careers page and applicant tracking), and Customer Service (a portal for customer complaints and reviews), among others.",
                    "Implemented department-scoped access control so each portal only exposes the tools relevant to that team, without developer involvement for routine content updates.",
                    "Integrated with core banking systems for real-time data such as exchange rates and account status where required."
                ))
                .build(),

            Project.builder()
                .name("CambodiaTrade.com")
                .url("cambodiatrade.com")
                .role("Contributing Developer")
                .period("2019 – 2022")
                .sortOrder(4)
                .stack(List.of("Laravel", "Vue.js", "Wing Bank / FI payments", "Logistics APIs"))
                .highlights(List.of(
                    "Contributed to the development of Cambodia's first national B2B2C e-commerce marketplace.",
                    "Platform now hosts 1,600+ products from registered SMEs, with integrated online payments (Wing Bank and partner FIs) and logistics for domestic and cross-border sales."
                ))
                .build(),

            Project.builder()
                .name("eCO Commerce")
                .url("ecoapp.asia")
                .role("Full-Stack Developer")
                .period("2018 – 2020")
                .sortOrder(5)
                .stack(List.of("OpenCart", "PHP", "MySQL", "Multi-Vendor", "Multi-language"))
                .highlights(List.of(
                    "Built a multi-vendor social commerce marketplace on OpenCart, supporting community-based vendors across cafes, restaurants, retail, and services.",
                    "Delivered multi-vendor storefronts, multi-currency (KHR / USD / THB) and multi-language (Khmer / English / Chinese) support, plus self-order, in-store pickup, and delivery checkout flows."
                ))
                .build(),

            Project.builder()
                .name("Cambodia Chamber of Commerce Directory")
                .url("cccbic.org")
                .role("Full-Stack Developer")
                .period("2017 – 2018")
                .sortOrder(6)
                .stack(List.of("Laravel", "MySQL"))
                .highlights(List.of(
                    "Built a comprehensive national business directory with advanced search and an admin management backend used by the Chamber to maintain its member registry."
                ))
                .build(),

            Project.builder()
                .name("Larue Cambodia")
                .url("larue.com.kh")
                .role("Full-Stack Developer & DevOps")
                .period("2016 – 2022")
                .sortOrder(7)
                .stack(List.of("Laravel", "OpenCart", "Vue.js", "MySQL", "AWS", "Nginx"))
                .highlights(List.of(
                    "Developed and maintained the official e-commerce platform for Larue — a premium beer brand distributed across Cambodia.",
                    "Built and deployed the full-stack storefront on OpenCart with custom Laravel integrations, handling product catalogs, promotions, and order management.",
                    "Managed AWS and Nginx server infrastructure, ensuring high availability and performance for the production environment.",
                    "Handled ongoing feature development, bug fixes, security patches, and deployment pipelines throughout 6 years of operation."
                ))
                .build(),

            Project.builder()
                .name("The Place Gym")
                .url("theplace.com.kh")
                .role("Web Developer")
                .period("2019 – 2022")
                .sortOrder(8)
                .stack(List.of("Laravel", "Vue.js", "MySQL", "Nginx"))
                .highlights(List.of(
                    "Built the official website for The Place — one of Phnom Penh's premium fitness and wellness centers.",
                    "Developed membership management features, class schedules, online inquiry forms, and a content management backend.",
                    "Maintained and optimized the site across multiple years, handling UI updates and backend improvements."
                ))
                .build(),

            Project.builder()
                .name("GS1 Cambodia Product Verify")
                .url(null)
                .appStoreUrl("https://apps.apple.com/kh/app/gs1-cambodia-product-verify/id6477498931")
                .playStoreUrl("https://play.google.com/store/apps/details?id=gs1cambodia.org.app")
                .role("Mobile Developer & Backend")
                .period("2016 – 2017")
                .sortOrder(9)
                .stack(List.of("Flutter", "Laravel", "REST APIs", "Barcode Scanning"))
                .highlights(List.of(
                    "Built a cross-platform product verification mobile app for GS1 Cambodia — the national barcode standards authority.",
                    "Implemented barcode and QR scanning to instantly verify product authenticity and retrieve GS1-registered member data.",
                    "Developed the Laravel REST API backend handling member registry queries and product lookup in real time.",
                    "Published on both the Apple App Store and Google Play Store, available to consumers and retailers across Cambodia."
                ))
                .build()
        ));
    }

    private void seedSkills() {
        skillCategoryRepository.saveAll(List.of(

            SkillCategory.builder()
                .name("Backend")
                .sortOrder(1)
                .items(List.of("Laravel", "Node.js (basic)", "PHP", "Java Spring Boot"))
                .build(),

            SkillCategory.builder()
                .name("Frontend")
                .sortOrder(2)
                .items(List.of("Vue.js", "Inertia.js", "Tailwind CSS"))
                .build(),

            SkillCategory.builder()
                .name("Database")
                .sortOrder(3)
                .items(List.of("MySQL", "PostgreSQL", "PL/SQL (basic understanding)"))
                .build(),

            SkillCategory.builder()
                .name("API")
                .sortOrder(4)
                .items(List.of("RESTful APIs", "JSON", "Third-party integration"))
                .build(),

            SkillCategory.builder()
                .name("Mobile")
                .sortOrder(5)
                .items(List.of("Flutter", "Cross-platform development"))
                .build(),

            SkillCategory.builder()
                .name("Infra & DevOps")
                .sortOrder(6)
                .items(List.of("Git", "Nginx", "Ubuntu / Linux", "DigitalOcean", "AWS", "Synology"))
                .build(),

            SkillCategory.builder()
                .name("Practices")
                .sortOrder(7)
                .items(List.of("RBAC", "2FA", "Production support", "System monitoring", "Troubleshooting"))
                .build()
        ));
    }
}
