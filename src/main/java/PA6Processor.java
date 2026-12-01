import java.io.FileNotFoundException;
import java.io.IOException;

public class PA6Processor {
    public static void run(String inputFile, String outputFile, String[] selections, String[] kUserSelections) {
        try {
            Validator.validateInputFile(inputFile);
            Validator.validateOutputPath(outputFile);
            process(inputFile, outputFile, selections, kUserSelections);
        } catch (FileNotFoundException e) {
            ErrorPrinter.printFileNotFound(inputFile);
        } catch (IllegalArgumentException e) {
            ErrorPrinter.print(e.getMessage());
        } catch (IOException e) {
            ErrorPrinter.print(e.getMessage());
        }
    }

    public static void process(String inputFile, String outputFile, String[] selections, String[] kUserSelections) throws IOException {
        System.out.println("PA6Processor.process says hello world");
    }
}
