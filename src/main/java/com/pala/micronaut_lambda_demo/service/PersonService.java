package com.pala.micronaut_lambda_demo.service;

import com.pala.micronaut_lambda_demo.exception.PersonAlreadyExistsException;
import com.pala.micronaut_lambda_demo.exception.PersonNotFoundException;
import com.pala.micronaut_lambda_demo.model.ContactInfo;
import com.pala.micronaut_lambda_demo.model.ContactType;
import com.pala.micronaut_lambda_demo.model.Person;
import com.pala.micronaut_lambda_demo.repository.PersonRepositoryMultiTable;
import io.micronaut.core.annotation.NonNull;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Singleton
public class PersonService {

    private static final Logger LOG = LoggerFactory.getLogger(PersonService.class);
    
    private final PersonRepositoryMultiTable personRepository;

    public PersonService(PersonRepositoryMultiTable personRepository) {
        this.personRepository = personRepository;
    }

    /**
     * Add a new person
     * @param person The person to add
     * @return The saved person with generated ID and timestamps
     * @throws IllegalArgumentException if person data is invalid
     */
    public Person addPerson(@NonNull Person person) {
        validatePersonData(person);

        LOG.info("Adding new person: {} {}", person.getFirstName(), person.getLastName());

        // Check if primary email already exists
        ContactInfo primaryEmail = person.getPrimaryEmail();
        if (primaryEmail != null && emailExists(primaryEmail.getValue())) {
            throw PersonAlreadyExistsException.withEmail(primaryEmail.getValue());
        }
        
        try {
            Person savedPerson = personRepository.save(person);
            LOG.info("Successfully added person with id: {}", savedPerson.getId());
            return savedPerson;
        } catch (Exception e) {
            LOG.error("Failed to add person: {} {}", person.getFirstName(), person.getLastName(), e);
            throw new RuntimeException("Failed to add person", e);
        }
    }

    /**
     * Get all persons
     * @return List of all persons
     */
    public List<Person> listPersons() {
        LOG.info("Retrieving all persons");
        
        try {
            List<Person> persons = personRepository.findAll();
            LOG.info("Successfully retrieved {} persons", persons.size());
            return persons;
        } catch (Exception e) {
            LOG.error("Failed to retrieve persons", e);
            throw new RuntimeException("Failed to retrieve persons", e);
        }
    }

    /**
     * Get a person by ID
     * @param id The person ID
     * @return Optional containing the person if found
     * @throws IllegalArgumentException if ID is null or empty
     */
    public Optional<Person> getPersonById(@NonNull String id) {
        LOG.info("Retrieving person by id: {}", id);
        
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Person ID cannot be null or empty");
        }
        
        try {
            Optional<Person> person = personRepository.findById(id);
            if (person.isPresent()) {
                LOG.info("Successfully found person with id: {}", id);
            } else {
                LOG.info("Person not found with id: {}", id);
            }
            return person;
        } catch (Exception e) {
            LOG.error("Failed to retrieve person by id: {}", id, e);
            throw new RuntimeException("Failed to retrieve person", e);
        }
    }

    /**
     * Get a person by email
     * @param email The email address
     * @return Optional containing the person if found
     * @throws IllegalArgumentException if email is null or empty
     */
    public Optional<Person> getPersonByEmail(@NonNull String email) {
        LOG.info("Retrieving person by email: {}", email);
        
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        try {
            Optional<Person> person = personRepository.findByEmail(email);
            if (person.isPresent()) {
                LOG.info("Successfully found person with email: {}", email);
            } else {
                LOG.info("Person not found with email: {}", email);
            }
            return person;
        } catch (Exception e) {
            LOG.error("Failed to retrieve person by email: {}", email, e);
            throw new RuntimeException("Failed to retrieve person by email", e);
        }
    }

    /**
     * Update a person
     * @param id The person ID
     * @param updatedPerson The updated person data
     * @return The updated person
     * @throws PersonNotFoundException if person not found
     */
    public Person updatePerson(@NonNull String id, @NonNull Person updatedPerson) {
        LOG.info("Updating person with id: {}", id);
        
        // Check if person exists
        Optional<Person> existingPerson = getPersonById(id);
        if (existingPerson.isEmpty()) {
            throw PersonNotFoundException.withId(id);
        }
        
        // Validate updated data
        validatePersonData(updatedPerson);
        
        // Check if email is being changed and if new email already exists
        ContactInfo newPrimaryEmail = updatedPerson.getPrimaryEmail();
        ContactInfo existingPrimaryEmail = existingPerson.get().getPrimaryEmail();
        
        if (newPrimaryEmail != null && 
            (existingPrimaryEmail == null || !newPrimaryEmail.getValue().equals(existingPrimaryEmail.getValue()))) {
            if (emailExists(newPrimaryEmail.getValue())) {
                throw PersonAlreadyExistsException.withEmail(newPrimaryEmail.getValue());
            }
        }
        
        try {
            // Preserve ID and timestamps
            updatedPerson.setId(id);
            updatedPerson.setCreatedAt(existingPerson.get().getCreatedAt());
            
            Person savedPerson = personRepository.save(updatedPerson);
            LOG.info("Successfully updated person with id: {}", id);
            return savedPerson;
        } catch (Exception e) {
            LOG.error("Failed to update person with id: {}", id, e);
            throw new RuntimeException("Failed to update person", e);
        }
    }

    /**
     * Delete a person by ID
     * @param id The person ID
     * @throws PersonNotFoundException if person not found
     */
    public void deletePerson(@NonNull String id) {
        LOG.info("Deleting person with id: {}", id);
        
        // Check if person exists
        if (getPersonById(id).isEmpty()) {
            throw PersonNotFoundException.withId(id);
        }
        
        try {
            personRepository.deleteById(id);
            LOG.info("Successfully deleted person with id: {}", id);
        } catch (Exception e) {
            LOG.error("Failed to delete person with id: {}", id, e);
            throw new RuntimeException("Failed to delete person", e);
        }
    }

    /**
     * Add contact information to a person
     * @param personId The person ID
     * @param contactInfo The contact information to add
     * @throws PersonNotFoundException if person not found
     */
    public void addContactInfo(@NonNull String personId, @NonNull ContactInfo contactInfo) {
        LOG.info("Adding contact info to person: {}", personId);
        
        // Check if person exists
        if (getPersonById(personId).isEmpty()) {
            throw PersonNotFoundException.withId(personId);
        }
        
        // Validate contact info
        validateContactInfo(contactInfo);
        
        try {
            personRepository.addContactInfo(personId, contactInfo);
            LOG.info("Successfully added contact info to person: {}", personId);
        } catch (Exception e) {
            LOG.error("Failed to add contact info to person: {}", personId, e);
            throw new RuntimeException("Failed to add contact info", e);
        }
    }

    /**
     * Delete contact information from a person
     * @param personId The person ID
     * @param contactId The contact ID
     * @param contactType The contact type
     * @throws PersonNotFoundException if person not found
     */
    public void deleteContactInfo(@NonNull String personId, @NonNull String contactId, @NonNull ContactType contactType) {
        LOG.info("Deleting contact info {} from person: {}", contactId, personId);
        
        // Check if person exists
        if (getPersonById(personId).isEmpty()) {
            throw PersonNotFoundException.withId(personId);
        }
        
        try {
            personRepository.deleteContactInfo(personId, contactId, contactType);
            LOG.info("Successfully deleted contact info {} from person: {}", contactId, personId);
        } catch (Exception e) {
            LOG.error("Failed to delete contact info {} from person: {}", contactId, personId, e);
            throw new RuntimeException("Failed to delete contact info", e);
        }
    }

    /**
     * Check if an email already exists in the system
     * @param email The email to check
     * @return true if email exists, false otherwise
     */
    private boolean emailExists(String email) {
        try {
            return personRepository.findByEmail(email).isPresent();
        } catch (Exception e) {
            LOG.warn("Error checking if email exists: {}", email, e);
            return false;
        }
    }

    /**
     * Validate person data
     * @param person The person to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePersonData(Person person) {
        if (person == null) {
            throw new IllegalArgumentException("Person cannot be null");
        }
        
        if (person.getFirstName() == null || person.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        
        if (person.getLastName() == null || person.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        
        // Validate contact information
        if (person.getEmails() != null) {
            person.getEmails().forEach(this::validateContactInfo);
        }
        
        if (person.getPhoneNumbers() != null) {
            person.getPhoneNumbers().forEach(this::validateContactInfo);
        }
    }

    /**
     * Validate contact information
     * @param contactInfo The contact info to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateContactInfo(ContactInfo contactInfo) {
        if (contactInfo == null) {
            throw new IllegalArgumentException("Contact info cannot be null");
        }
        
        if (contactInfo.getValue() == null || contactInfo.getValue().trim().isEmpty()) {
            throw new IllegalArgumentException("Contact value is required");
        }
        
        if (contactInfo.getType() == null) {
            throw new IllegalArgumentException("Contact type is required");
        }
        
        // Type-specific validation
        if (contactInfo.getType() == ContactType.EMAIL && !contactInfo.isValidEmail()) {
            throw new IllegalArgumentException("Invalid email format: " + contactInfo.getValue());
        }
        
        if (contactInfo.getType() == ContactType.PHONE && !contactInfo.isValidPhone()) {
            throw new IllegalArgumentException("Invalid phone format: " + contactInfo.getValue());
        }
    }
}
