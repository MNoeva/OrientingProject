package com.orienting.controller;

import com.orienting.command.Command;
import com.orienting.command.CommandWithInputs;
import com.orienting.common.dto.*;
import com.orienting.common.enums.UserRole;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Arguments;
import com.orienting.utils.Messages;
import com.orienting.utils.JsonFormatter;
import org.modelmapper.internal.Pair;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class UserController extends OrientingMainController {

    public UserController(Map<String, Menu> menus, String hostAndPort) {
        super(menus, hostAndPort, Messages.REST_API_USERS_ENDPOINT);
    }

    public void addUserMenu() {
        Menu usersMenu = new Menu(Messages.MANAGE_USERS_MENU,
                List.of(getLoggedInUser(), getAllUsers(), getUserById(),
                        getAllCoaches(), getAllCompetitors(), getUserWithCoachesById(), getLoggedInUserWithCoaches(), getUserWithRequestedCompetitionsById(),
                        getLoggedInUserWithRequestedCompetitions(), getAllUsersInClubById(), getAllCompetitorsInClubById(), getAllCoachesInClubById(), getAllUsersInClub(), getAllCoachesInClub(), getAllCompetitorsInClub(), getLoginUserClub(),
                        deleteUserByUserId(), leftClubById(), leftClubLoggedInUser(), makeCoach(), removeCoach(), addClubToUser(), addClubToLoggedInUser(), updateUserByUserIdPatch(), updateUserByUserIdPut(), updateLoggedInUserPatch(), updateLoggedInUserPut(), addUser(), backToThePreviousMenu(), logout()));
        menus.put(Messages.MANAGE_USERS_MENU, usersMenu);
    }

    private MenuEntry getLoggedInUser() {
        return new MenuEntry(Messages.GET_INFORMATION_ABOUT_ME_ENTRY, new Command(() -> {
            UserDto userDto = (UserDto) makeRequest(null, url + Messages.ME_ENDPOINT, Messages.GET_METHOD, new UserDto());
            System.out.println(JsonFormatter.formatJson(userDto));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COACH, UserRole.ADMIN, UserRole.COMPETITOR));
    }

    private MenuEntry getAllUsers() {
        return new MenuEntry(Messages.GET_ALL_USERS_ENTRY, new CommandWithInputs(List.of(Arguments.pageNumber, Arguments.pageSize), (args) -> {
            Pair<Integer, Integer> page = validatePaginationFields(args.get(0).getValue(), args.get(1).getValue());
            String endpoint = MessageFormat.format(Messages.PAGINATION_ENDPOINT, page.getLeft(), page.getRight());
            PaginationPairDto<UserDto> result = (PaginationPairDto<UserDto>) makeRequest(null, url + endpoint, Messages.GET_METHOD, new PaginationPairDto<>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COACH, UserRole.ADMIN));

    }

    private MenuEntry getUserById() {
        return new MenuEntry(Messages.GET_USER_BY_ID_ENTRY, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + MessageFormat.format(Messages.METHOD_BY_CRITERIA, validateId(args.getFirst().getValue())), Messages.GET_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry getAllCoaches() {
        return new MenuEntry(Messages.GET_ALL_COACHES_ENTRY, new Command(() -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_COACHES_CRITERIA, Messages.GET_METHOD, new ArrayList<CompetitorsAndCoachesDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));

    }

    private MenuEntry getAllCompetitors() {
        return new MenuEntry(Messages.GET_ALL_COMPETITORS_ENTRY, new Command(() -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_COMPETITORS_CRITERIA, Messages.GET_METHOD, new ArrayList<CompetitorsAndCoachesDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry getUserWithCoachesById() {
        return new MenuEntry(Messages.GET_USERS_WITH_COACHES_ENTRY, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            CompetitorsWithCoachesDto result = (CompetitorsWithCoachesDto) makeRequest(null, url + Messages.WITH_COACHES_BY_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new CompetitorsWithCoachesDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry getLoggedInUserWithCoaches() {
        return new MenuEntry(Messages.GET_ME_WITH_COACHES_ENTRY, new Command(() -> {
            CompetitorsWithCoachesDto result = (CompetitorsWithCoachesDto) makeRequest(null, url + Messages.WITH_COACHES_CRITERIA, Messages.GET_METHOD, new CompetitorsWithCoachesDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COMPETITOR));
    }

    private MenuEntry getUserWithRequestedCompetitionsById() {
        return new MenuEntry(Messages.GET_USER_WITH_REQUESTED_COMPETITIONS, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            UsersWithRequestedCompetitionsDto result = (UsersWithRequestedCompetitionsDto) makeRequest(null, url + Messages.WITH_COMPETITIONS_BY_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new UsersWithRequestedCompetitionsDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry getLoggedInUserWithRequestedCompetitions() {
        return new MenuEntry(Messages.GET_ME_WITH_REQUESTED_COMPETITIONS, new Command(() -> {
            UsersWithRequestedCompetitionsDto result = (UsersWithRequestedCompetitionsDto) makeRequest(null, url + Messages.WITH_COMPETITIONS_CRITERIA, Messages.GET_METHOD, new UsersWithRequestedCompetitionsDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry getAllUsersInClubById() {
        return new MenuEntry(Messages.GET_ALL_USERS_IN_CLUB, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_USERS_IN_CLUB_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new ArrayList<CompetitorsAndCoachesDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry getAllCompetitorsInClubById() {
        return new MenuEntry(Messages.GET_ALL_COMPETITORS_IN_CLUB, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_COMPETITORS_IN_CLUB_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new ArrayList<CompetitorsAndCoachesDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry getAllCoachesInClubById() {
        return new MenuEntry(Messages.GET_ALL_COACHES_IN_CLUB, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_COACHES_IN_CLUB_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new ArrayList<CompetitorsAndCoachesDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry getAllUsersInClub() {
        return new MenuEntry(Messages.GET_ALL_COMPETITORS_AND_COACHES_FROM_CLUB, new Command(() -> {
            AllUsersInClubDto result = (AllUsersInClubDto) makeRequest(null, url + Messages.ALL_COMPETITORS_AND_COACHES_IN_MY_CLUB_CRITERIA, Messages.GET_METHOD, new AllUsersInClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry getAllCoachesInClub() {
        return new MenuEntry(Messages.GET_ALL_COACHES_FROM_MY_CLUB, new Command(() -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_COACHES_IN_MY_CLUB_CRITERIA, Messages.GET_METHOD, new ArrayList<AllUsersInClubDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry getAllCompetitorsInClub() {
        return new MenuEntry(Messages.GET_ALL_COMPETITORS_FROM_MY_CLUB, new Command(() -> {
            List<CompetitorsAndCoachesDto> result = (List<CompetitorsAndCoachesDto>) makeRequest(null, url + Messages.ALL_COMPETITORS_IN_MY_CLUB_CRITERIA, Messages.GET_METHOD, new ArrayList<AllUsersInClubDto>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry getLoginUserClub() {
        return new MenuEntry(Messages.GET_MY_CLUB_ENTRY, new Command(() -> {
            ClubDto result = (ClubDto) makeRequest(null, url + Messages.CLUB_CRITERIA, Messages.GET_METHOD, new ClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));
    }

    private MenuEntry deleteUserByUserId() {
        return new MenuEntry(Messages.DELETE_USER_BY_ID, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REMOVE_CRITERIA + validateId(args.getFirst().getValue()), Messages.DELETE_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry leftClubById() {
        return new MenuEntry(Messages.REMOVE_CLUB_BY_ID, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.LEFT_CLUB_BY_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN));

    }

    private MenuEntry leftClubLoggedInUser() {
        return new MenuEntry(Messages.LEAVE_CLUB, new Command(() -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.LEFT_CLUB_CRITERIA, Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.COMPETITOR, UserRole.COACH));

    }

    private MenuEntry makeCoach() {
        return new MenuEntry(Messages.MAKE_COACH_BY_USER_ID, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.MAKE_COACH_CRITERIA + validateId(args.getFirst().getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));

    }

    private MenuEntry removeCoach() {
        return new MenuEntry(Messages.REMOVE_COACH_BY_USER_ID, new CommandWithInputs(List.of(Arguments.userId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.REMOVE_COACH_CRITERIA + validateId(args.getFirst().getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));

    }

    private MenuEntry addClubToUser() {
        return new MenuEntry(Messages.ADD_CLUB_TO_USER_BY_ID, new CommandWithInputs(List.of(Arguments.userId, Arguments.clubId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.ADD_CLUB_CRITERIA + validateId(args.get(0).getValue()) + Messages.SLASH + validateId(args.get(1).getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN));

    }

    private MenuEntry addClubToLoggedInUser() {
        return new MenuEntry(Messages.ADD_CLUB, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            UserDto result = (UserDto) makeRequest(null, url + Messages.ADD_CLUB_CRITERIA + validateId(args.getFirst().getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry updateUserByUserIdPatch() {
        return new MenuEntry(Messages.UPDATE_USER_PATCH, new CommandWithInputs(List.of(Arguments.userId, Arguments.email, Arguments.password, Arguments.firstName, Arguments.lastName, Arguments.phoneNumber, Arguments.group, Arguments.role, Arguments.clubId, Arguments.clubName), (args) -> {
            UserUpdateDto userUpdateDto = new UserUpdateDto(args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue(), args.get(7).getValue(), args.get(8).getValue(), args.get(9).getValue());
            UserDto result = (UserDto) makeRequest(userUpdateDto, url + Messages.UPDATE_BY_ID_USER_CRITERIA + validateId(args.get(0).getValue()), Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry updateUserByUserIdPut() {
        return new MenuEntry(Messages.UPDATE_USER_PUT, new CommandWithInputs(List.of(Arguments.userId, Arguments.email, Arguments.password, Arguments.firstName, Arguments.lastName, Arguments.phoneNumber, Arguments.group, Arguments.role, Arguments.clubId, Arguments.clubName), (args) -> {
            UserUpdateDto userUpdateDto = new UserUpdateDto(args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue(), args.get(7).getValue(), args.get(8).getValue(), args.get(9).getValue());
            UserDto result = (UserDto) makeRequest(userUpdateDto, url + Messages.UPDATE_BY_ID_USER_CRITERIA + validateId(args.get(0).getValue()), Messages.PUT_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry updateLoggedInUserPatch() {
        return new MenuEntry(Messages.UPDATE_ME_PATCH, new CommandWithInputs(List.of(Arguments.email, Arguments.password, Arguments.firstName, Arguments.lastName, Arguments.phoneNumber, Arguments.group, Arguments.role, Arguments.clubId, Arguments.clubName), (args) -> {
            UserUpdateDto userUpdateDto = new UserUpdateDto(args.get(0).getValue(), args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue(), args.get(7).getValue(), args.get(8).getValue());
            UserDto result = (UserDto) makeRequest(userUpdateDto, url + Messages.UPDATE_ME_CRITERIA, Messages.PATCH_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry updateLoggedInUserPut() {
        return new MenuEntry(Messages.UPDATE_ME_PUT, new CommandWithInputs(List.of(Arguments.email, Arguments.password, Arguments.firstName, Arguments.lastName, Arguments.phoneNumber, Arguments.group, Arguments.role, Arguments.clubId, Arguments.clubName), (args) -> {
            UserUpdateDto userUpdateDto = new UserUpdateDto(args.get(0).getValue(), args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue(), args.get(7).getValue(), args.get(8).getValue());
            UserDto result = (UserDto) makeRequest(userUpdateDto, url + Messages.UPDATE_ME_CRITERIA, Messages.PUT_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    private MenuEntry addUser() {
        return new MenuEntry(Messages.ADD_USER, new CommandWithInputs(List.of(Arguments.email, Arguments.password, Arguments.firstName, Arguments.lastName, Arguments.ucn, Arguments.phoneNumber, Arguments.group, Arguments.role, Arguments.clubId, Arguments.clubName), (args) -> {
            UserCreationDto user = new UserCreationDto(args.get(0).getValue(), args.get(1).getValue(), args.get(2).getValue(), args.get(3).getValue(), args.get(4).getValue(), args.get(5).getValue(), args.get(6).getValue(), args.get(7).getValue(), args.get(8).getValue(), args.get(9).getValue());
            UserDto result = (UserDto) makeRequest(user, url, Messages.POST_METHOD, new UserDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_USERS_MENU);
        }), List.of(UserRole.ADMIN));
    }
}
