package com.orienting.utils;

import com.orienting.menu.Argument;

public class Arguments {
    public static Argument userId = new Argument("user id");
    public static Argument email = new Argument("email");
    public static Argument password = new Argument("password");
    public static Argument firstName = new Argument("first name");
    public static Argument lastName = new Argument("last name");
    public static Argument ucn = new Argument("ucn");
    public static Argument phoneNumber = new Argument("phone number");
    public static  Argument group = new Argument("group");
    public static Argument role = new Argument("role");

    public static Argument clubId = new Argument("club id");
    public static Argument clubName = new Argument("club name");
    public static Argument city = new Argument("city");

    public static Argument compId = new Argument("competition id");
    public static Argument competitionName = new Argument("competition name");
    public static Argument date = new Argument("date");
    public static Argument time = new Argument("time");
    public static Argument deadline = new Argument("deadline");
    public static Argument location = new Argument("location");
    public static Argument coordinates = new Argument("coordinates");
    public static Argument pageSize = new Argument("page size");
    public static Argument pageNumber = new Argument("page number");

    public static Argument filePaths = new Argument("file paths (comma-separated, leave blank for none)");
    public static Argument requiredFilePaths = new Argument("file paths (comma-separated)");
    public static Argument downloadTarget = new Argument("target file path: ");

}
