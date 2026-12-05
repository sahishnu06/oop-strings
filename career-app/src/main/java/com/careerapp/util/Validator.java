package com.careerapp.util;

import com.careerapp.exception.ValidationException;
import com.careerapp.model.Career;
import com.careerapp.model.LearningResource;
import com.careerapp.model.Qualification;
import com.careerapp.model.SkillRating;
import com.careerapp.model.SkillRequirement;
import com.careerapp.model.Student;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Year;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Central input-validation rules. Every method throws a {@link ValidationException}
 * whose message can be shown to the user as it is, so the GUI only needs to catch
 * the exception and display {@code getMessage()}.
 */
public final class Validator {

    /** Pragmatic email pattern: something@something.tld with no spaces. */
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    /** Letters (including accented letters), spaces, apostrophes, hyphens and full stops. */
    private static final Pattern NAME = Pattern.compile("^[\\p{L} .'-]+$");

    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_TEXT_LENGTH = 1000;
    public static final int MAX_SALARY = 1_000_000;
    public static final int MAX_YEAR_OF_STUDY = 7;

    private Validator() {
        // utility class: not instantiable
    }

    /** @return the trimmed value; fails if it is null or blank */
    public static String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    /** @return the trimmed value; fails if blank or longer than {@code maxLength} */
    public static String requireText(String value, String fieldName, int maxLength) throws ValidationException {
        String trimmed = requireText(value, fieldName);
        if (trimmed.length() > maxLength) {
            throw new ValidationException(fieldName + " must be " + maxLength + " characters or fewer.");
        }
        return trimmed;
    }

    public static String validateName(String name) throws ValidationException {
        String trimmed = requireText(name, "Name", MAX_NAME_LENGTH);
        if (!NAME.matcher(trimmed).matches()) {
            throw new ValidationException("Name can only contain letters, spaces, apostrophes and hyphens.");
        }
        return trimmed;
    }

    /** @return the email trimmed and lower-cased, so that look-ups are case-insensitive */
    public static String validateEmail(String email) throws ValidationException {
        String trimmed = requireText(email, "Email", MAX_NAME_LENGTH).toLowerCase();
        if (!EMAIL.matcher(trimmed).matches()) {
            throw new ValidationException("Please enter a valid email address, for example name@example.com.");
        }
        return trimmed;
    }

    /** Passwords need at least 8 characters, including a letter and a digit, and no spaces. */
    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }
        if (password.chars().noneMatch(Character::isLetter) || password.chars().noneMatch(Character::isDigit)) {
            throw new ValidationException("Password must contain at least one letter and one number.");
        }
        if (password.chars().anyMatch(Character::isWhitespace)) {
            throw new ValidationException("Password cannot contain spaces.");
        }
    }

    public static void validatePasswordConfirmation(String password, String confirmation) throws ValidationException {
        if (confirmation == null || !confirmation.equals(password)) {
            throw new ValidationException("The two passwords do not match.");
        }
    }

    /** Parses a whole number typed into a text field and checks it is within a range. */
    public static int parseInt(String text, String fieldName, int min, int max) throws ValidationException {
        String trimmed = requireText(text, fieldName);
        int value;
        try {
            value = Integer.parseInt(trimmed.replace(",", ""));
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " must be a whole number.");
        }
        return requireRange(value, fieldName, min, max);
    }

    public static int requireRange(int value, String fieldName, int min, int max) throws ValidationException {
        if (value < min || value > max) {
            throw new ValidationException(fieldName + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    /** Accepts an empty value (links are optional) or a well-formed http/https web address. */
    public static String validateOptionalUrl(String url) throws ValidationException {
        if (url == null || url.isBlank()) {
            return "";
        }
        String trimmed = url.trim();
        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException e) {
            throw new ValidationException("Link is not a valid web address.");
        }
        String scheme = uri.getScheme();
        boolean web = "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        if (!web || uri.getHost() == null) {
            throw new ValidationException("Link must start with http:// or https:// and include a website.");
        }
        return trimmed;
    }

    // ---- Whole-object validation, called before anything is saved ----

    public static void validateStudentProfile(Student student) throws ValidationException {
        requireText(student.getCourse(), "Course", MAX_NAME_LENGTH);
        requireRange(student.getYearOfStudy(), "Year of study", 1, MAX_YEAR_OF_STUDY);
        Set<Integer> seen = new HashSet<>();
        for (SkillRating rating : student.getSkills()) {
            if (!seen.add(rating.getSkill().getId())) {
                throw new ValidationException("The skill '" + rating.getSkill().getName() + "' is listed twice.");
            }
        }
        for (Qualification q : student.getQualifications()) {
            validateQualification(q);
        }
    }

    public static void validateQualification(Qualification q) throws ValidationException {
        requireText(q.getTitle(), "Qualification title", MAX_NAME_LENGTH);
        requireText(q.getInstitution(), "Institution", MAX_NAME_LENGTH);
        requireText(q.getLevel(), "Qualification level", MAX_NAME_LENGTH);
        requireRange(q.getYearAwarded(), "Year awarded", 1950, Year.now().getValue() + 6);
    }

    public static void validateCareer(Career career) throws ValidationException {
        requireText(career.getTitle(), "Career title", MAX_NAME_LENGTH);
        if (career.getSector() == null) {
            throw new ValidationException("Please choose a sector for the career.");
        }
        requireText(career.getDescription(), "Description", MAX_TEXT_LENGTH);
        requireRange(career.getAverageSalary(), "Average salary", 0, MAX_SALARY);
        if (career.getRequirements().isEmpty()) {
            throw new ValidationException("A career needs at least one required skill.");
        }
        Set<Integer> seen = new HashSet<>();
        for (SkillRequirement r : career.getRequirements()) {
            if (!seen.add(r.getSkill().getId())) {
                throw new ValidationException("The skill '" + r.getSkill().getName() + "' is required twice.");
            }
        }
    }

    public static void validateResource(LearningResource resource) throws ValidationException {
        requireText(resource.getTitle(), "Resource title", MAX_NAME_LENGTH);
        requireText(resource.getProvider(), "Provider", MAX_NAME_LENGTH);
        if (resource.getSkill() == null) {
            throw new ValidationException("Please choose the skill this resource develops.");
        }
        if (resource.getType() == null) {
            throw new ValidationException("Please choose a resource type.");
        }
        resource.setUrl(validateOptionalUrl(resource.getUrl()));
    }
}
