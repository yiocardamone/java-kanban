package controller;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import managers.TaskManager;
import tasks.Epic;
import tasks.Subtask;
import tasks.Task;
import utils.Formatter;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

import com.google.gson.Gson;

import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.*;


public class HttpTaskServer {

    private static final int PORT = 8080;

    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    public static final int RESPONSE_CODE_OK = 200;
    public static final int RESPONSE_CODE_BAD_REQUEST = 400;
    public static final int RESPONSE_CODE_NOT_FOUND = 404;
    public static final int RESPONSE_CODE_METHOD_NOT_ALLOWED = 405;
    public static final int RESPONSE_CODE_NOT_ACCEPTABLE = 406;

    private static final String ENDPOINT_BASE = "tasks";
    private static final String ENDPOINT_TASK_OPERATIONS = "task";
    private static final String ENDPOINT_SUBTASK_OPERATIONS = "subtask";
    private static final String ENDPOINT_EPIC_OPERATIONS = "epic";
    private static final String ENDPOINT_HISTORY = "history";
    private static final String ENDPOINT_EPIC_SUBTASKS = "epic";

    private static final Gson gson;

    static {
        gson = Formatter.createGson();
    }

    private final HttpServer httpServer;
    private final TaskManager taskManager;

    public HttpTaskServer(TaskManager taskManager) throws IOException {
        this.taskManager = taskManager;

        InetSocketAddress inetSocketAddress = new InetSocketAddress(PORT);
        httpServer = HttpServer.create();
        httpServer.bind(inetSocketAddress, 0);

        httpServer.createContext("/tasks", new TasksHandler());
    }

    public void start() {
        httpServer.start();
        System.out.println("HTTP-сервер запущен на " + PORT + " порту!");
    }


    public void stop() {
        httpServer.stop(0);
        System.out.println("HTTP-сервер остановлен на " + PORT + " порту!");
    }

    class Response {
        HttpExchange exchange;
        int responseCode;
        String responseBody;

        public Response(HttpExchange exchange, int responseCode, String responseBody) {
            this.exchange = exchange;
            this.responseCode = responseCode;
            this.responseBody = responseBody;
        }

        public void writeResponse() throws IOException {
            exchange.sendResponseHeaders(responseCode, 0);
            if (responseBody != null) {
                exchange.getResponseBody().write(responseBody.getBytes(DEFAULT_CHARSET));
            }
        }
    }

    class TasksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) {
            try {
                String requestPath = exchange.getRequestURI().getPath();
                String[] pathParts = requestPath.split("/");

                Response response;
                if (!ENDPOINT_BASE.equals(pathParts[1])) {

                    response = new Response(exchange, RESPONSE_CODE_NOT_FOUND, null);

                } else if (pathParts.length == 2) {
                    System.out.printf("Handling /%s/%n", ENDPOINT_BASE);

                    response = handleSimpleGetRequest(exchange, taskManager::getPrioritizedTasks);

                } else if (pathParts.length == 3) {
                    switch (pathParts[2]) {
                        case ENDPOINT_TASK_OPERATIONS:
                            System.out.printf("Handling /%s/%s%n", ENDPOINT_BASE, ENDPOINT_TASK_OPERATIONS);

                            response = handleTasks(exchange, Task.class,
                                    taskManager::getTask, taskManager::getTasks,
                                    taskManager::addNewTask, taskManager::updateTask,
                                    taskManager::removeTask, taskManager::deleteTasks);

                            break;
                        case ENDPOINT_SUBTASK_OPERATIONS:
                            System.out.printf("Handling /%s/%s%n", ENDPOINT_BASE, ENDPOINT_SUBTASK_OPERATIONS);

                            response = handleTasks(exchange, Subtask.class,
                                    taskManager::getSubtask, taskManager::getSubtasks,
                                    taskManager::addNewSubtask, taskManager::updateSubtask,
                                    taskManager::removeSubtask, taskManager::deleteSubtasks);

                            break;
                        case ENDPOINT_EPIC_OPERATIONS:
                            System.out.printf("Handling /%s/%s%n", ENDPOINT_BASE, ENDPOINT_EPIC_OPERATIONS);

                            response = handleTasks(exchange, Epic.class,
                                    taskManager::getEpic, taskManager::getEpics,
                                    taskManager::addNewEpic, taskManager::updateEpic,
                                    taskManager::removeEpic, taskManager::deleteEpics);

                            break;
                        case ENDPOINT_HISTORY:
                            System.out.printf("Handling /%s/%s%n", ENDPOINT_BASE, ENDPOINT_HISTORY);

                            response = handleSimpleGetRequest(exchange, taskManager::getHistory);

                            break;
                        default:
                            response = new Response(exchange, RESPONSE_CODE_NOT_FOUND, null);
                    }
                } else if (pathParts.length == 4 && ENDPOINT_SUBTASK_OPERATIONS.equals(pathParts[2])
                        && ENDPOINT_EPIC_SUBTASKS.equals(pathParts[3])) {
                    System.out.printf("Handling /%s/%s/%s%n",
                            ENDPOINT_BASE, ENDPOINT_SUBTASK_OPERATIONS, ENDPOINT_EPIC_SUBTASKS);
                    response = handleEpicSubtasks(exchange);
                } else {
                    response = new Response(exchange, RESPONSE_CODE_BAD_REQUEST, null);
                }
                response.writeResponse();
            } catch (IOException e) {
                System.out.println("Ошибка выполнения запроса: " + e.getMessage());
            } finally {
                exchange.close();
            }
        }

            private Response handleSimpleGetRequest (HttpExchange exchange, Supplier < Object > supplier) {
                String requestMethod = exchange.getRequestMethod();
                if (!"GET".equals(requestMethod)) {
                    return new Response(exchange, RESPONSE_CODE_METHOD_NOT_ALLOWED, null);
                }
                String response = gson.toJson(supplier.get());
                return new Response(exchange, RESPONSE_CODE_OK, response);
            }

            private Response handleEpicSubtasks (HttpExchange exchange){
                String requestMethod = exchange.getRequestMethod();
                String requestQuery = exchange.getRequestURI().getQuery();
                if (!"GET".equals(requestMethod)) {
                    return new Response(exchange, RESPONSE_CODE_METHOD_NOT_ALLOWED, null);
                }
                Integer id = getIdRequestQuery(requestQuery);
                if (id == null) {
                    return new Response(exchange, RESPONSE_CODE_BAD_REQUEST, null);
                }
                List<Subtask> subtasks = taskManager.getEpicSubtasks(id);
                if (subtasks == null) {
                    return new Response(exchange, RESPONSE_CODE_NOT_FOUND, null);
                }
                String response = gson.toJson(subtasks);
                return new Response(exchange, RESPONSE_CODE_OK, response);
            }

            private <T extends Task > Response handleTasks(HttpExchange exchange, Class < T > taskClass,
                    IntFunction < T > taskGetter, Supplier < Map < Integer, T >> allTasksGetter,
                    UnaryOperator < T > taskAdder, Predicate < T > taskUpdater,
                    IntPredicate taskRemover, Action taskDeleter) throws IOException {

                String requestMethod = exchange.getRequestMethod();
                String requestQuery = exchange.getRequestURI().getQuery();

                switch (requestMethod) {
                    case "GET":
                        if (requestQuery == null) {
                            return new Response(exchange, RESPONSE_CODE_OK, gson.toJson(allTasksGetter.get()));
                        } else {
                            Integer id = getIdRequestQuery(requestQuery);
                            if (id == null) {
                                return new Response(exchange, RESPONSE_CODE_BAD_REQUEST, null);
                            }
                            T task = taskGetter.apply(id);
                            if (task == null) {
                                return new Response(exchange, RESPONSE_CODE_NOT_FOUND, null);
                            }
                            return new Response(exchange, RESPONSE_CODE_OK, gson.toJson(task));
                        }
                    case "POST":
                        String requestBody = new String(exchange.getRequestBody().readAllBytes(), DEFAULT_CHARSET);

                        JsonElement jsonElement = JsonParser.parseString(requestBody);
                        if (!jsonElement.isJsonObject()) {
                            return new Response(exchange, RESPONSE_CODE_BAD_REQUEST, null);
                        }
                        T task = gson.fromJson(requestBody, taskClass);
                        if (task == null) {
                            return new Response(exchange, RESPONSE_CODE_BAD_REQUEST, null);
                        }

                        if (jsonElement.getAsJsonObject().get("id") == null) {
                            task = taskAdder.apply(task);
                            if (task == null) {
                                return new Response(exchange, RESPONSE_CODE_NOT_ACCEPTABLE, null);
                            }
                            return new Response(exchange, RESPONSE_CODE_OK, gson.toJson(task));
                        } else {
                            return new Response(exchange, taskUpdater.test(task) ? RESPONSE_CODE_OK : RESPONSE_CODE_NOT_ACCEPTABLE, null);
                        }
                    case "DELETE":
                        if (requestQuery == null) {
                            taskDeleter.run();
                            return new Response(exchange, RESPONSE_CODE_OK, null);
                        } else {
                            Integer id = getIdRequestQuery(requestQuery);
                            if (id == null) {
                                return new Response(exchange, RESPONSE_CODE_BAD_REQUEST, null);
                            }
                            return new Response(exchange, taskRemover.test(id) ? RESPONSE_CODE_OK : RESPONSE_CODE_NOT_ACCEPTABLE, null);
                        }
                    default:
                        return new Response(exchange, RESPONSE_CODE_METHOD_NOT_ALLOWED, null);
                }
            }

            private Integer getIdRequestQuery(String requestQuery){
                Optional<String> id = Arrays.stream(requestQuery.split("&"))
                        .map(s -> s.split("="))
                        .filter(words -> words.length == 2 && "id".equals(words[0]))
                        .map(words -> words[1])
                        .findFirst();
                if (id.isEmpty()) {
                    return null;
                }
                try {
                    return Integer.valueOf(id.get());
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }
    }


