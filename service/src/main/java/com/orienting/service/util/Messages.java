package com.orienting.service.util;

public class Messages {
    //Competitions
    public static final String COMPETITION_NOT_EXIST_BY_ID = "Competition with id {0} does not exist!";
    public static final String COMPETITION_NOT_EXIST_BY_NAME= "Competition with name {0} does not exist!";
    public static final String ERROR_UPLOADING_FILE = "Error uploading file for competition {0} : {1}";
    public static final String UPLOAD_SUCCESSFULLY = "Files uploaded successfully!";
    public static final String COMPETITION_CANNOT_BE_NULL = "Competition cannot be null!";
    public static final String COMPETITION_NAME_CANNOT_BE_EMPTY = "Competition name cannot be empty!";
    public static final String COMPETITION_ALREADY_EXIST = "Competition already exist!";
    public static final String COMPETITION_DATE_CANNOT_BE_EMPTY = "Competition date cannot be empty!";
    public static final String COMPETITION_DEADLINE_CANNOT_BE_EMPTY = "Competition deadline cannot be empty!";



    //Clubs
    public static final String CLUB_CANNOT_BE_NULL = "Club cannot be null!";
    public static final String CLUB_NAME_CANNOT_BE_EMPTY = "Club name cannot be empty!";
    public static final String CLUB_CITY_CANNOT_BE_EMPTY = "Club city cannot be empty!";
    public static final String CLUB_ALREADY_EXIST = "Club already exist!";
    public static final String CLUB_NOT_EXIST_BY_ID = "Club with id {0} does not exist!";
    public static final String CLUB_NAME = "Found club with name {}";
    public static final String GETTING_CLUB_BY_ID = "Getting club with id {} ";


    //LOGS

    //Competitions
    public static final String COMPETITION_BY_DATE = "Searching competitions by date {}";
    public static final String COMPETITION_NAMES = "Found competitions are: {}";
    public static final String ALL_COMPETITIONS = "Retrieved {} competitions from page {}";
    public static final String GETTING_COMPETITION_BY_ID = "Getting competition with id {} ";
    public static final String COMPETITION_NAME = "Found competition with name {}";
    public static final String UPLOADING_FILES_SUCCESSFULLY = "Successfully uploaded files to competition {}";
    public static final String NO_COMPETITIONS_FOUND = "No competitions found for date: {}";
    public static final String SUCCESSFULLY_COMPETITION_CREATION = "Competition created successfully with ID: {}";
    public static final String SUCCESSFULLY_COMPETITION_DELETION = "Competition with id {} is successfully deleted!";
    public static final String SUCCESSFULLY_COMPETITION_UPDATE = "Competition with id {} is successfully updated!";
    public static final String UPLOADING_FILES = "Uploading file {} for competition {} ";

    public static final String FILE_ALREADY_EXIST = "File {} already exists. Skipping upload.";
    public static final String UNABLE_TO_CALCULATE_FILE_HASH = "Unable to calculate file hash";

    //Clubs

    public static final String ALL_CLUBS = "Retrieved {} clubs from page {}";
    public static final String SUCCESSFULLY_CLUB_CREATION = "Club created successfully with ID: {}";
    public static final String SUCCESSFULLY_CLUB_UPDATE = "Club with id {} is successfully updated!";
    public static final String SUCCESSFULLY_CLUB_DELETION = "Club with id {} is successfully deleted!";

    public static final String DEADLINE_WARNING = "Deadline must be before date of competition!";

    public static final String NO_FILES_FOUND = "No files found for this competition!";
    public static final String ERROR_ZIP_FILE = "Error creating ZIP file";
    public static final String ZIP_FILE_CREATION = "ZIP file is created";
    public static final String GETTING_ALL_USERS_IN_CLUB = "Getting all users in club with id {}";
    public static final String GETTING_ALL_COMPETITORS_IN_CLUB = "Getting all competitors in club with id {}";
    public static final String GETTING_ALL_COACHES_IN_CLUB = "Getting all coaches in club with id {}";
    public static final String USER_IS_ALREADY_COACH = "User with that id is already coach to club!";

    //Users
    public static final String ALL_USERS = "Retrieved {} users from page {}";
    public static final String GETTING_USER_BY_ID = "Getting user with id {} ";
    public static final String GETTING_USER_BY_EMAIL = "Getting user with email {} ";

    public static final String USER_NOT_EXIST_BY_ID = "User with id {0} does not exist!";
    public static final String USER_NOT_EXIST_BY_EMAIL = "User with email {0} does not exist!";


    public static final String USER_CANNOT_BE_NULL = "User cannot be null!";
    public static final String USER_FIRST_NAME_CANNOT_BE_EMPTY = "User name cannot be empty!";
    public static final String USER_LAST_NAME_CANNOT_BE_EMPTY = "User name cannot be empty!";

    public static final String USER_EMAIL_CANNOT_BE_EMPTY = "User email cannot be empty!";
    public static final String USER_PASSWORD_CANNOT_BE_EMPTY = "User password cannot be empty!";
    public static final String USER_UCN_CANNOT_BE_EMPTY = "User UCN cannot be empty!";

    public static final String USER_ALREADY_EXIST = "User already exist!";
    public static final String ROLE_IS_MANDATORY = "The role is mandatory!";
    public static final String SUCCESSFULLY_USER_CREATION = "User created successfully with ID: {}";
    public static final String COACH_AND_COMPETITION_ROLE = "Role must be COACH or COMPETITOR!";
    public static final String SUCCESSFULLY_UPDATE_USER = "User updated successfully with ID: {}";
    public static final String SUCCESSFULLY_USER_DELETION = "User with id {} is successfully deleted!";
    public static final String USER_NOT_FOUND = "User with email {0} not found!";
    public static final String CANNOT_FIND_ALGORITHM = "Cannot find given algorithm!";
    public static final String SUCCESSFULLY_REFRESH_TOKEN_CREATION = "Refresh token is created successfully!";
    public static final String REFRESH_TOKEN_NOT_FOUND = "Refresh token not found!";
    public static final String REFRESH_TOKEN_REVOKED = "Refresh token has been revoked";
    public static final String REFRESH_TOKEN_EXPIRED = "Refresh token has expired";
    public static final String SUCCESSFULLY_LOGOUT = "Successfully logout!";
    public static final String SUCCESSFULLY_LOGIN = "Successfully login!";
    public static final String SUCCESSFULLY_REFRESH_TOKEN = "Successfully refresh token!";


    public static final String USER_DOES_NOT_BELONG_TO_CLUB = "User does not belong to club!";
    public static final String USER_BELONG_TO_CLUB = "User belong to club!";
    public static final String USER_MUST_BE_COMPETITOR = "User must be competitor!";
    public static final String GETTING_ALL_COACHES = "Getting all coaches!";
    public static final String GETTING_ALL_COMPETITORS = "Getting all competitors!";
    public static final String GETTING_ALL_COACHES_BY_USER_ID = "Getting all coaches by given user with id {}!";
    public static final String GETTING_ALL_COMPETITIONS_BY_USER_ID = "Getting all competitions by given user with id {}!";
    public static final String USER_LEFT_CLUB ="User with id {} left club with name {}";
    public static final String COACH_ROLE = "Role must be COACH!";
    public static final String COMPETITOR_ROLE = "Role must be COMPETITOR!";
    public static final String USER_IS_COMPETITOR = "User with that id is competitor!";
    public static final String CANNOT_UPDATE_COACH = "Cannot update that coach!";
    public static final String CANNOT_UPDATE_USER_BY_GIVEN_ID = "Cannot update user with that id!";
    public static final String ADD_COACH_TO_CLUB = "Added coach with id {} to club with id {}";
    public static final String ADD_CLUB_TO_USER = "Added club with id {} to user with id {}";
    public static final String CANNOT_CHANGE_ROLE = "Cannot change role!";
    public static final String CANNOT_MANAGE_COACH = "Cannot manage coach with id {0}!";
    public static final String CANNOT_MANAGE_USER = "Cannot manage user with id {0}!";
    public static final String USER_HAS_REQUEST = "User has already request!";
    public static final String CANNOT_REQUEST_PARTICIPATION = "Cannot request participation! The deadline is %s!";
    public static final String USER_NOT_REQUEST_FOR_COMPETITION = "User does not have request for this competition!";
    public static final String CANNOT_REMOVE_PARTICIPATION = "Cannot remove participation!";
    public static final String GETTING_COMPETITION_BY_NAME = "Getting competition by name {}";
    public static final String CANNOT_DELETE_YOURSELF = "User cannot delete yourself!";
    public static final String CANNOT_DELETE_COACH_BY_ID = "Cannot delete coach with id {0}!";
    public static final String CANNOT_DELETE_USER_BY_ID = "Cannot delete user with id {0}!";


    public static final String AUTH_EMAIL = "api.auth.email";
    public static final String AUTH_PASSWORD = "api.auth.password";
    public static final String AUTH_NAME = "api.auth.name";
    public static final String AUTH_UCN = "api.auth.ucn";
    public static final String APPLICATION_PROPERTIES = "/application.properties";



}
