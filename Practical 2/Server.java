import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static final int PORT = 2323;

    public static void main(String[] args) throws IOException {
        Database db = new Database();
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server running on port " + PORT);

        while (true) {
            Socket clientServer = serverSocket.accept();
            System.out.println("Client connected: " + clientServer.getInetAddress());
            new Thread(() -> handleClient(clientServer, db)).start();
        }
    }

    private static void handleClient(Socket clientServer, Database db) {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(clientServer.getInputStream()));
                PrintWriter out = new PrintWriter(clientServer.getOutputStream(), true)) {
            out.println("=== Appointment Manager ===");

            while (true) {
                printMainMenu(out);
                String choice = in.readLine();

                switch (choice) {
                    case "1":
                        addAppointment(in, out, db);
                        break;

                    case "2":
                        out.println(db.displayAll().isEmpty()
                                ? "No appointments found."
                                : db.displayAll());
                        break;

                    case "3":
                        searchMenu(in, out, db);
                        break;

                    case "4":
                        deleteAppointment(in, out, db);
                        break;

                    case "5":
                        editAppointment(in, out, db);
                        break;

                    case "0":
                        out.println("Goodbye!");
                        return;

                    default:
                        out.println("Invalid choice.");
                        out.flush();
                }
            }

        } catch (IOException e) {
            System.out.println("Client disconnected.");
        }
    }

    private static void printMainMenu(PrintWriter out) {
        out.println("\n1. Add");
        out.println("2. List");
        out.println("3. Search");
        out.println("4. Delete");
        out.println("5. Edit");
        out.println("0. Exit");
        out.print("Choice: ");
    }

    private static void addAppointment(BufferedReader in, PrintWriter out, Database db) throws IOException {
        out.print("Date (YYYY-MM-DD): ");
        out.flush();
        String date = in.readLine();

        out.print("Time (HH:MM): ");
        out.flush();
        String time = in.readLine();

        out.print("Person: ");
        out.flush();
        String person = in.readLine();

        out.print("Description: ");
        out.flush();
        String desc = in.readLine();

        db.add(new Appointment(date, time, person, desc));
        out.println("Appointment added.");
        out.flush();
    }

    private static void searchMenu(BufferedReader in, PrintWriter out, Database db) throws IOException {
        out.println("\n1. By person");
        out.println("2. By time");
        out.println("3. By keyword");
        out.print("Choice: ");
        out.flush();

        String choice = in.readLine();
        ArrayList<Appointment> results = new ArrayList<>();

        switch (choice) {
            case "1":
                out.print("Enter person: ");
                out.flush();
                results = db.searchByPerson(in.readLine());
                break;

            case "2":
                out.print("Enter time: ");
                out.flush();
                results = db.searchByTime(in.readLine());
                break;

            case "3":
                out.print("Enter keyword: ");
                out.flush();
                results = db.searchByWord(in.readLine());
                break;

            default:
                out.println("Invalid choice.");
                return;
        }

        if (results.isEmpty()) {
            out.println("No results found.");
            out.flush();
        } else {
            results.forEach(out::println);
        }
    }

    private static void deleteAppointment(BufferedReader in, PrintWriter out, Database db) throws IOException {
        out.println(db.displayAll());
        out.flush();

        out.print("Index to delete: ");
        out.flush();

        try {
            int index = Integer.parseInt(in.readLine());
            db.delete(index);
            out.println("Deleted.");
            out.flush();
        } catch (Exception e) {
            out.println("Invalid index.");
            out.flush();
        }
    }

    private static void editAppointment(BufferedReader in, PrintWriter out, Database db) throws IOException {

        if (db.size() == 0) {
            out.println("No appointments available.");
            return;
        }

        out.println(db.displayAll());
        out.flush();
        out.print("Index to edit: ");
        out.flush();

        int index;
        try {
            index = Integer.parseInt(in.readLine());
        } catch (NumberFormatException e) {
            out.println("Invalid index.");
            return;
        }

        Appointment a = db.get(index);

        if (a == null) {
            out.println("Invalid index.");
            return;
        }

        while (true) {
            out.println("\nEditing appointment:");
            out.println(a);

            out.println("1. Edit Date");
            out.println("2. Edit Time");
            out.println("3. Edit Person");
            out.println("4. Edit Description");
            out.println("0. Done");
            out.print("Choice: ");
            out.flush();

            String choice = in.readLine();

            switch (choice) {
                case "1":
                    out.print("New date: ");
                    out.flush();
                    a.setDate(in.readLine());
                    break;

                case "2":
                    out.print("New time: ");
                    out.flush();

                    a.setTime(in.readLine());
                    break;

                case "3":
                    out.print("New person: ");
                    out.flush();

                    a.setPerson(in.readLine());
                    break;

                case "4":
                    out.print("New description: ");
                    out.flush();

                    a.setDescription(in.readLine());
                    break;

                case "0":
                    db.saveToFile();
                    out.println("Changes saved.");
                    out.flush();

                    return;

                default:
                    out.println("Invalid choice.");
                    out.flush();

            }
        }
    }
}