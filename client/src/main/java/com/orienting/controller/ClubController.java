package com.orienting.controller;

import com.orienting.command.CommandWithInputs;
import com.orienting.common.dto.ClubDto;
import com.orienting.common.dto.ClubWithUsersDto;
import com.orienting.common.dto.PaginationPairDto;
import com.orienting.common.enums.UserRole;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Arguments;
import com.orienting.utils.Messages;
import com.orienting.utils.JsonFormatter;
import org.modelmapper.internal.Pair;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class ClubController extends OrientingMainController {

    public ClubController(Map<String, Menu> menus, String hostAndPort) {
        super(menus, hostAndPort, Messages.REST_API_CLUBS_ENDPOINT);
    }

    public void addClubMenu(AuthenticationController authenticationController) {
        Menu clubsMenu = new Menu(Messages.MANAGE_CLUBS_MENU,
                List.of(getAllClubsWithUsers(), getClubById(), getClubWithUsersById(), addClub(), deleteClubById(), updateClubByIdPut(), updateClubByIdPatch(), backToThePreviousMenu(), authenticationController.logout()));
        menus.put(Messages.MANAGE_CLUBS_MENU, clubsMenu);
    }

    public MenuEntry getAllClubs() {
        return new MenuEntry(Messages.GET_ALL_CLUBS, new CommandWithInputs(List.of(Arguments.pageNumber, Arguments.pageSize), (args) -> {
            Pair<Integer, Integer> page = validatePaginationFields(args.get(0).getValue(), args.get(1).getValue());
            String endpoint = MessageFormat.format(Messages.PAGINATION_ENDPOINT, page.getLeft(), page.getRight());
            PaginationPairDto<ClubDto> result = (PaginationPairDto<ClubDto>) makeRequest(null, url + endpoint, Messages.GET_METHOD, new PaginationPairDto<>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MAIN_MENU);
        }), null);
    }

    private MenuEntry getAllClubsWithUsers() {
        return new MenuEntry(Messages.GET_ALL_CLUBS_WITH_USERS, new CommandWithInputs(List.of(Arguments.pageNumber, Arguments.pageSize), (args) -> {
            Pair<Integer, Integer> page = validatePaginationFields(args.get(0).getValue(), args.get(1).getValue());
            String endpoint = MessageFormat.format(Messages.PAGINATION_ENDPOINT, page.getLeft(), page.getRight());
            PaginationPairDto<ClubDto> result = (PaginationPairDto<ClubDto>) makeRequest(null, url + Messages.CLUB_WITH_USERS_CRITERIA + endpoint, Messages.GET_METHOD, new PaginationPairDto<>());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry getClubById() {
        return new MenuEntry(Messages.GET_CLUB_BY_ID, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            ClubDto result = (ClubDto) makeRequest(null, url + Messages.SLASH + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new ClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry getClubWithUsersById() {
        return new MenuEntry(Messages.GET_CLUB_BY_ID_WITH_USERS, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            ClubWithUsersDto result = (ClubWithUsersDto) makeRequest(null, url + Messages.CLUB_WITH_USERS_BY_ID_CRITERIA + validateId(args.getFirst().getValue()), Messages.GET_METHOD, new ClubWithUsersDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN, UserRole.COACH));
    }

    private MenuEntry addClub() {
        return new MenuEntry(Messages.ADD_CLUB_ENTRY, new CommandWithInputs(List.of(Arguments.clubName, Arguments.city), (args) -> {
            ClubDto club = new ClubDto(args.get(0).getValue(), args.get(1).getValue());
            ClubDto result = (ClubDto) makeRequest(club, url, Messages.POST_METHOD, new ClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry deleteClubById() {
        return new MenuEntry(Messages.DELETE_CLUB_ENTRY, new CommandWithInputs(List.of(Arguments.clubId), (args) -> {
            ClubDto result = (ClubDto) makeRequest(null, url + Messages.SLASH + validateId(args.get(0).getValue()), Messages.DELETE_METHOD, new ClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN));

    }

    private MenuEntry updateClubByIdPatch() {
        return new MenuEntry(Messages.UPDATE_CLUB_PATCH_ENTRY, new CommandWithInputs(List.of(Arguments.clubId, Arguments.clubName, Arguments.city), (args) -> {
            ClubDto club = new ClubDto(args.get(1).getValue(), args.get(2).getValue());
            ClubDto result = (ClubDto) makeRequest(club, url + Messages.SLASH + validateId(args.get(0).getValue()), Messages.PATCH_METHOD, new ClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN));
    }

    private MenuEntry updateClubByIdPut() {
        return new MenuEntry(Messages.UPDATE_CLUB_PUT_ENTRY, new CommandWithInputs(List.of(Arguments.clubId, Arguments.clubName, Arguments.city), (args) -> {
            ClubDto club = new ClubDto(args.get(1).getValue(), args.get(2).getValue());
            ClubDto result = (ClubDto) makeRequest(club, url + Messages.SLASH + validateId(args.get(0).getValue()), Messages.PUT_METHOD, new ClubDto());
            if (result != null)
                System.out.println(JsonFormatter.formatJson(result));
            showMenu(Messages.MANAGE_CLUBS_MENU);
        }), List.of(UserRole.ADMIN));
    }
}
