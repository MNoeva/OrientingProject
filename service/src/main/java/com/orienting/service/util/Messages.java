package com.orienting.service.util;

public class Messages {
    //Competitions
    public static final String COMPETITION_NOT_EXIST_BY_ID = "Competition with id {0} does not exist!";
    public static final String ERROR_UPLOADING_FILE = "Error uploading file for competition with id {0} : {1}";
    public static final String UPLOAD_SUCCESSFULLY = "Files uploaded successfully!";
    public static final String COMPETITION_CANNOT_BE_NULL = "Competition cannot be null!";
    public static final String COMPETITION_NAME_CANNOT_BE_EMPTY = "Competition name cannot be empty!";
    public static final String COMPETITION_ALREADY_EXIST = "Competition already exist!";


    //Clubs
    public static final String CLUB_CANNOT_BE_NULL = "Club cannot be null!";
    public static final String CLUB_NAME_CANNOT_BE_EMPTY = "Club name cannot be empty!";
    public static final String CLUB_CITY_CANNOT_BE_EMPTY = "Club city cannot be empty!";
    public static final String CLUB_ALREADY_EXIST = "Club already exist!";
    public static final String CLUB_NOT_EXIST_BY_ID = "Club with id {0} does not exist!";
    public static final String CLUB_NAME = "Found club with name {}";
    public static final String CLUB_BY_ID = "Getting club with id {} ";





    //LOGS

    //Competitions
    public static final String COMPETITION_BY_DATE = "Searching competitions by date {}";
    public static final String COMPETITION_NAMES = "Found competitions are: {}";
    public static final String ALL_COMPETITIONS = "Retrieved {} competitions from page {}";
    public static final String COMPETITION_BY_ID = "Getting competition with id {} ";
    public static final String COMPETITION_NAME = "Found competition with name {}";
    public static final String UPLOADING_FILES_SUCCESSFULLY = "Successfully uploaded files to competition with id {}";
    public static final String NO_COMPETITIONS_FOUND = "No competitions found for date: {}";
    public static final String SUCCESSFULLY_COMPETITION_CREATION = "Competition created successfully with ID: {}";
    public static final String SUCCESSFULLY_COMPETITION_DELETION = "Competition with id {} is successfully deleted!";
    public static final String SUCCESSFULLY_COMPETITION_UPDATE = "Competition with id {} is successfully updated!";
    public static final String UPLOADING_FILES = "Uploading file {} for competition with id {} ";

    public static final String FILE_ALREADY_EXIST = "File {} already exists. Skipping upload.";
    public static final String UNABLE_TO_CALCULATE_FILE_HASH ="Unable to calculate file hash";

    //Clubs

    public static final String ALL_CLUBS = "Retrieved {} clubs from page {}";
    public static final String SUCCESSFULLY_CLUB_CREATION = "Club created successfully with ID: {}";
    public static final String SUCCESSFULLY_CLUB_UPDATE = "Club with id {} is successfully updated!";
    public static final String SUCCESSFULLY_CLUB_DELETION = "Club with id {} is successfully deleted!";

    public static final String DEADLINE_WARNING = "Deadline must be before date of competition!";

    public static final String NO_FILES_FOUND = "No files found for this competition!";
    public static final String ERROR_ZIP_FILE = "Error creating ZIP file";
    public static final String ZIP_FILE_CREATION = "ZIP file is created";

}
