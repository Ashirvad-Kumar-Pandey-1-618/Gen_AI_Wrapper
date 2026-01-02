package com.example.GenAI.dto;

    import jakarta.validation.constraints.Email;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.Size;

    public class ContactForm {
        @NotBlank
        @Size(max = 100)
        private String name;

        @NotBlank
        @Email
        @Size(max = 150)
        private String email;

        @Size(max = 150)
        private String subject;

        @NotBlank
        @Size(max = 2000)
        private String message;

        // Getters
        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getSubject() {
            return subject;
        }

        public String getMessage() {
            return message;
        }

        // Setters
        public void setName(String name) {
            this.name = name;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }