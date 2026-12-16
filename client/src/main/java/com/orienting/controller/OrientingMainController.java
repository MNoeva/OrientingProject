package com.orienting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.orienting.command.Command;
import com.orienting.common.dto.AuthenticationResponseDto;
import com.orienting.common.enums.UserRole;
import com.orienting.context.UserContext;
import com.orienting.menu.Menu;
import com.orienting.menu.MenuEntry;
import com.orienting.utils.Messages;
import org.modelmapper.internal.Pair;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.orienting.menu.MenuSwitch.showMenu;

public class OrientingMainController {
    protected Map<String, Menu> menus;
    protected String url;

    public OrientingMainController(Map<String, Menu> menus, String hostAndPort, String requestMap) {
        this.menus = menus;
        this.url = hostAndPort.concat(requestMap);
    }

    protected Object makeRequest(Object object, String url, String httpMethod, Object responseType) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        try {
            String requestBody = null;
            if (httpMethod.equals(Messages.POST_METHOD) || httpMethod.equals(Messages.PUT_METHOD) || httpMethod.equals(Messages.PATCH_METHOD)) {
                if (object instanceof String) {
                    requestBody = (String) object;
                } else {
                    requestBody = objectMapper.writeValueAsString(object);
                }
            }
            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header(Messages.ACCEPT_HEADER, Messages.APPLICATION_JSON)
                    .header(Messages.AUTHORIZATION_HEADER, Messages.BEARER + UserContext.getToken());
            if (requestBody != null) {
                requestBuilder.header(Messages.CONTENT_TYPE_HEADER, Messages.APPLICATION_JSON);
            }
            HttpRequest.BodyPublisher bodyPublisher = requestBody != null ? HttpRequest.BodyPublishers.ofString(requestBody) : HttpRequest.BodyPublishers.noBody();
            requestBuilder.method(httpMethod, bodyPublisher);
            HttpRequest request = requestBuilder.build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int responseCode = response.statusCode();
            if (responseCode == HttpURLConnection.HTTP_OK
                    || responseCode == HttpURLConnection.HTTP_CREATED
                    || responseCode == HttpURLConnection.HTTP_ACCEPTED
                    || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                if (responseCode == HttpURLConnection.HTTP_NO_CONTENT || response.body().isBlank() || responseType == null) {
                    return null;
                }
                return objectMapper.readValue(response.body(), responseType.getClass());
            } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                AuthenticationController authenticationController = new AuthenticationController(menus, url);
                AuthenticationResponseDto authResponse = authenticationController.refreshToken();
                if (authResponse != null) {
                    UserContext.setToken(authResponse.getAccessToken());
                    UserContext.setRefreshToken(authResponse.getRefreshToken());
                    return makeRequest(object, url, httpMethod, responseType);
                }
            } else {
                System.out.println(Messages.HTTP_ERROR + responseCode);
                System.out.println(Messages.HTTP_RESPONSE + response.body());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    protected static Integer validateId(String id) {
        if (id.matches(Messages.DIGIT_MATCH)) {
            return Integer.parseInt(id);
        } else if (id.matches(Messages.EMPTY_STRING)) {
            return null;
        } else {
            return -1;
        }
    }

    protected Object makeMultipartRequest(Object jsonPart, String jsonPartName, String filesPartName, List<String> filePaths, String url, String httpMethod, Object responseType) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.findAndRegisterModules();
            String boundary = Messages.BOUNDARY + System.currentTimeMillis();
            byte[] body = buildMultipartBody(objectMapper, boundary, jsonPart, jsonPartName, filesPartName, filePaths);

            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header(Messages.ACCEPT_HEADER, Messages.APPLICATION_JSON)
                    .header(Messages.AUTHORIZATION_HEADER, Messages.BEARER + UserContext.getToken())
                    .header(Messages.CONTENT_TYPE_HEADER, Messages.MULTIPART_FORM_DATA + boundary)
                    .method(httpMethod, HttpRequest.BodyPublishers.ofByteArray(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int responseCode = response.statusCode();
            if (responseCode == HttpURLConnection.HTTP_OK
                    || responseCode == HttpURLConnection.HTTP_CREATED
                    || responseCode == HttpURLConnection.HTTP_ACCEPTED
                    || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
                if (responseCode == HttpURLConnection.HTTP_NO_CONTENT || response.body().isBlank() || responseType == null) {
                    return null;
                }
                if (responseType instanceof String) {
                    return response.body();
                }
                return objectMapper.readValue(response.body(), responseType.getClass());
            } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                AuthenticationController authenticationController = new AuthenticationController(menus, url);
                AuthenticationResponseDto authResponse = authenticationController.refreshToken();
                if (authResponse != null) {
                    UserContext.setToken(authResponse.getAccessToken());
                    UserContext.setRefreshToken(authResponse.getRefreshToken());
                    return makeMultipartRequest(jsonPart, jsonPartName, filesPartName, filePaths, url, httpMethod, responseType);
                }
            } else {
                System.out.println(Messages.HTTP_ERROR + responseCode);
                System.out.println(Messages.HTTP_RESPONSE + response.body());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private static byte[] buildMultipartBody(ObjectMapper objectMapper, String boundary, Object jsonPart,
                                             String jsonPartName, String filesPartName, List<String> filePaths) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        String delimiter = "--" + boundary + "\r\n";

        if (jsonPart != null) {
            String json = objectMapper.writeValueAsString(jsonPart);
            out.write(delimiter.getBytes(StandardCharsets.UTF_8));
            out.write((MessageFormat.format(Messages.CONTENT_DISPOSITION, jsonPartName)).getBytes(StandardCharsets.UTF_8));
            out.write((MessageFormat.format(Messages.CONTENT_TYPE_MULTIPART, Messages.APPLICATION_JSON)).getBytes(StandardCharsets.UTF_8));
            out.write(json.getBytes(StandardCharsets.UTF_8));
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
        }

        if (filePaths != null) {
            for (String rawPath : filePaths) {
                Path path = Path.of(rawPath);
                byte[] fileBytes = Files.readAllBytes(path);
                String fileName = path.getFileName().toString();
                String contentType = Files.probeContentType(path);
                if (contentType == null) {
                    contentType = Messages.APPLICATION_OCTET_STREAM;
                }
                out.write(delimiter.getBytes(StandardCharsets.UTF_8));
                out.write((MessageFormat.format(Messages.CONTENT_DISPOSITION_WITH_FILENAME, filesPartName, fileName))
                        .getBytes(StandardCharsets.UTF_8));
                out.write((MessageFormat.format(Messages.CONTENT_TYPE_MULTIPART, contentType)).getBytes(StandardCharsets.UTF_8));
                out.write(fileBytes);
                out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            }
        }

        out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    protected void downloadToFile(String url, String targetPath) {
        try {
            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header(Messages.AUTHORIZATION_HEADER, Messages.BEARER + UserContext.getToken())
                    .GET()
                    .build();
            HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            int responseCode = response.statusCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                Path target = Path.of(targetPath);
                Files.write(target, response.body());
                System.out.println(Messages.FILE_DOWNLOADED + target.toAbsolutePath());
            } else if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
                AuthenticationController authenticationController = new AuthenticationController(menus, url);
                AuthenticationResponseDto authResponse = authenticationController.refreshToken();
                if (authResponse != null) {
                    UserContext.setToken(authResponse.getAccessToken());
                    UserContext.setRefreshToken(authResponse.getRefreshToken());
                    downloadToFile(url, targetPath);
                }
            } else {
                System.out.println(Messages.HTTP_ERROR + responseCode);
                System.out.println(Messages.HTTP_RESPONSE + new String(response.body(), StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected static List<String> parseFilePaths(String rawInput) {
        List<String> paths = new ArrayList<>();
        if (rawInput == null || rawInput.isBlank()) {
            return paths;
        }
        for (String part : rawInput.split(",")) {
            if (!Files.exists(Path.of(part))) {
                System.err.println(Messages.FILE_NOT_FOUND + part);
                continue;
            }
            paths.add(part);
        }
        return paths;
    }

    protected static Pair<Integer, Integer> validatePaginationFields(String pageNumber, String pageSize) {
        Integer pageNumberInt = validatePaginationFields(pageNumber);
        Integer pageSizeInt = validatePaginationFields(pageSize);
        return getPaginationDefaults(pageNumberInt, pageSizeInt);
    }

    private static Integer validatePaginationFields(String id) {
        if (id.matches(Messages.DIGIT_MATCH)) {
            return Integer.parseInt(id);
        } else {
            return -1;
        }
    }

    private static Pair<Integer, Integer> getPaginationDefaults(Integer pageNumber, Integer pageSize) {
        int defaultPageNumber = (pageNumber == null || pageNumber <= 0) ? 0 : pageNumber;
        int defaultPageSize = (pageSize == null || pageSize <= 0) ? 10 : pageSize;

        return Pair.of(defaultPageNumber, defaultPageSize);
    }

    protected MenuEntry backToThePreviousMenu() {
        return new MenuEntry(Messages.BACK_TO_THE_PREVIOUS_MENU_ENTRY, new Command(() -> showMenu(Messages.LOGGED_IN_USER_MENU)), List.of(UserRole.ADMIN, UserRole.COACH, UserRole.COMPETITOR));
    }

    protected MenuEntry goToMain() {
        return new MenuEntry(Messages.GO_TO_THE_MAIN_MENU_ENTRY, new Command(() -> showMenu(Messages.MAIN_MENU)), null);
    }

}
