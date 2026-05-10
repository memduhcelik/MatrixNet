import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            return;
        }

        String inputFile = args[0];
        String outputFile = args[1];

        try (Scanner scanner = new Scanner(new File(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            MatrixNet net = new MatrixNet(writer);

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    net.processCommand(line);
                }
            }

        } catch (FileNotFoundException e) {
        } catch (IOException e) {
        }
    }
}