public class TextGenerator {

    // generates a text based on the given probability from standard input
    public static void main(String[] args) {
        // read command-line arguments and StdIn
        int k = Integer.parseInt(args[0]);
        final int T = Integer.parseInt(args[1]);
        String text = StdIn.readAll();

        // create new model and a StringBuilder to make augmenting the kgram
        // easier.
        MarkovModel model = new MarkovModel(text, k);
        StringBuilder kgram = new StringBuilder(text.substring(0, k));

        // Print the first k characters
        StdOut.print(kgram);

        // for loop repeats T - k times
        for (int i = 0; i < T - k; i++) {
            char next = model.random(kgram.toString());
            StdOut.print(next);
            kgram.append(next).deleteCharAt(0);
        }
    }
}
