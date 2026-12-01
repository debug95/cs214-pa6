public final class ProcessorChooser {
    private ProcessorChooser() {
    }

    static void processorHandler(String[] args) {
        if (args.length == 2) {
            PA1Processor.run(args[0], args[1]);
            return;
        }

        if (args.length < 3) {
            throw new IllegalArgumentException("Error: incorrect number of arguments");
        }

        handleMode(args);
    }

    private static void handleMode(String[] args) {
        switch (args[2]) {
            case "-a":
                PA2Processor.run(args[0], args[1]);
                break;

            case "-u":
                PA3Processor.run(args[0], args[1]);
                break;

            case "-p":
                PA4Processor.run(args[0], args[1]);
                break;

            case "-r":
                handlePA5Recommendations(args);
                break;

            case "-s":
                handlePA6Recommendations(args);
                break;

            default:
                throw new IllegalArgumentException("Error: invalid third argument");
        }
    }

    private static void handlePA5Recommendations(String[] args) {
        if (args.length < 4) {
            throw new IllegalArgumentException("Error: must select at least one song for recommendations");
        }

        String[] selections = java.util.Arrays.copyOfRange(args, 3, args.length);

        PA5Processor.run(args[0], args[1], selections);
    }

    private static void handlePA6Recommendations(String[] args) {
        if (args.length < 5) {
            throw new IllegalArgumentException(
                    "Error: there are less than 5 arguments present, please provide an input file, " +
                            "output file, -s, a number for K, and at least one song");
        }

        if (Integer.parseInt(args[3]) < 1) {
            throw new IllegalArgumentException("Error: K must be greater than or equal to 1");
        }

        String[] selections = java.util.Arrays.copyOfRange(args, 4, args.length);

        if (selections.length < Integer.parseInt(args[3])) {
            throw new IllegalArgumentException(
                    "Error: there are less than K songs present, please provide at least K songs");
        }

        String[] kUserProvidedSongs = java.util.Arrays.copyOfRange(args, 4, 4 + Integer.parseInt(args[3]));

        PA6Processor.run(args[0], args[1], selections, kUserProvidedSongs);
    }
}