import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static final int PORT = 2323;

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String CYAN = "\u001B[36m";
    private static final String RED = "\u001B[31m";

    static int counter = 0;

    public static void main(String[] args) throws IOException {
        Database db = new Database();
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server running on port " + PORT);

        while (true) {
            Socket clientServer = serverSocket.accept();
            System.out.println("Client connected: " + clientServer.getInetAddress());
            System.out.println("Number of clients connected: " + (++counter));
            new Thread(() -> handleClient(clientServer, db)).start();
        }
    }

    private static void handleClient(Socket clientServer, Database db) {
        try (
            InputStream in = clientServer.getInputStream();
            OutputStream out = clientServer.getOutputStream()
        ) {
            
            while (true) {
                printMainMenu(out);
                String choice = readLine(in, out).trim();

                switch (choice) {
                    case "1":
                        addAppointment(in, out, db);
                        break;
                    case "2":
                        listAppointments(in, out, db);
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
                        out.write("Goodbye!\n".getBytes());
                        out.flush();
                        return;
                    default:
                        out.write("Invalid choice.\n".getBytes());
                        out.flush();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Client disconnected.");
        }
    }

    private static void printMainMenu(OutputStream out) throws IOException {
        out.write("\033[2J\033[H".getBytes());
        out.write((CYAN + "=== Appointment Manager ===\n" + RESET).getBytes());
        
        out.write((CYAN + "1. Add\n2. List\n3. Search\n4. Delete\n5. Edit\n0. Exit\n" + RESET).getBytes());

        out.write("Choice: ".getBytes());
        out.flush();
    }

    private static void addAppointment(InputStream in, OutputStream out, Database db) throws IOException {
        out.write("Date (YYYY-MM-DD): ".getBytes()); out.flush();
        String date = readLine(in, out);

        out.write("Time (HH:MM): ".getBytes()); out.flush();
        String time = readLine(in, out);

        out.write("Person: ".getBytes()); out.flush();
        String person = readLine(in, out);

        out.write("Description: ".getBytes()); out.flush();
        String desc = readLine(in, out);

        db.add(new Appointment(date, time, person, desc));
        out.write((GREEN + "Appointment added.\n" + RESET).getBytes());
        out.flush();
    }

    private static void listAppointments(InputStream in, OutputStream out, Database db) throws IOException{
      String list = db.displayAll();
    if (list.isEmpty()) list = "No appointments found.\r\n";

    for (String line : list.split("\r\n")) {
        out.write((line + "\r\n").getBytes());
        out.flush();
    }

    out.write("Press Enter to return to menu...\r\n".getBytes());
    out.flush();

    readLine(in, out);
    }

    private static void searchMenu(InputStream in, OutputStream out, Database db) throws IOException {
        out.write("\n1. By person\n2. By time\n3. By keyword\nChoice: ".getBytes());
        out.flush();

        String choice = readLine(in, out).trim();
        ArrayList<Appointment> results = new ArrayList<>();

        switch (choice) {
            case "1":
                out.write("Enter person: ".getBytes()); out.flush();
                results = db.searchByPerson(readLine(in, out));
                break;
            case "2":
                out.write("Enter time: ".getBytes()); out.flush();
                results = db.searchByTime(readLine(in, out));
                break;
            case "3":
                out.write("Enter keyword: ".getBytes()); out.flush();
                results = db.searchByWord(readLine(in, out));
                break;
            default:
                out.write("Invalid choice.\n".getBytes());
                out.flush();
                return;
        }

        if (results.isEmpty()) {
            out.write("No results found.\n".getBytes());
            out.flush();
        } else {
            for (Appointment a : results) {
                out.write((a + "\n").getBytes());
                out.flush();
            }
        }
        out.flush();
    }

    private static void deleteAppointment(InputStream in, OutputStream out, Database db) throws IOException {
        out.write((db.displayAll() + "\n").getBytes()); out.flush();
        out.write("Index to delete: ".getBytes()); out.flush();

        try {
            int index = Integer.parseInt(readLine(in, out).trim());
            Appointment removed = db.delete(index);

            out.write((removed !=null? "Deleted.\n" : "Invalid index.\n").getBytes());
        } catch (Exception e) {
            out.write("Invalid index.\n".getBytes());
        }
        out.flush();
    }

    private static void editAppointment(InputStream in, OutputStream out, Database db) throws IOException {
        if (db.size() == 0) {
            out.write("No appointments available.\n".getBytes());
            out.flush();
            return;
        }

        out.write((db.displayAll() + "\n").getBytes()); out.flush();
        out.write("Index to edit: ".getBytes()); out.flush();

        int index;
        try {
            index = Integer.parseInt(readLine(in, out).trim());
        } catch (NumberFormatException e) {
            out.write("Invalid index.\n".getBytes());
            out.flush();
            return;
        }

        Appointment a = db.get(index);
        if (a == null) {
            out.write("Invalid index.\n".getBytes());
            out.flush();
            return;
        }

        while (true) {
            out.write(("\nEditing appointment:\n" + a + "\n").getBytes());
            out.write("1. Edit Date\n2. Edit Time\n3. Edit Person\n4. Edit Description\n0. Done\nChoice: ".getBytes());
            out.flush();

            String choice = readLine(in, out).trim();
            switch (choice) {
                case "1":
                    out.write("New date: ".getBytes()); out.flush();
                    a.setDate(readLine(in, out));
                    break;
                case "2":
                    out.write("New time: ".getBytes()); out.flush();
                    a.setTime(readLine(in, out));
                    break;
                case "3":
                    out.write("New person: ".getBytes()); out.flush();
                    a.setPerson(readLine(in, out));
                    break;
                case "4":
                    out.write("New description: ".getBytes()); out.flush();
                    a.setDescription(readLine(in, out));
                    break;
                case "0":
                    db.saveToFile();
                    out.write("Changes saved.\n".getBytes());
                    out.flush();
                    return;
                default:
                    out.write((RED + "Invalid choice.\n" + RESET).getBytes());
                    out.flush();
            }
        }
    }

    private static String readLine(InputStream in, OutputStream out) throws IOException {
        StringBuilder sb = new StringBuilder();
        int b;

        while ((b = in.read()) != -1) {
            if (b == '\r') continue;

            if (b == '\n') {
                out.write('\n');
                out.flush();
                break;
            }

            if (b == 8 || b == 127) { 
                if (sb.length() > 0) {
                    sb.deleteCharAt(sb.length() - 1);
                    out.write("\b \b".getBytes());
                    out.flush();
                }
                continue;
            }

            sb.append((char) b);
            //out.write(b);
           out.flush();
        }
        return sb.toString();
    }
}