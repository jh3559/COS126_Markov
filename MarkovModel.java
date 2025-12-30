public class MarkovModel {

    // total number of possible characters
    private static final int ASCII = 128;

    // table keeping track of kgram frequency
    private ST<String, Integer> freqtable = new ST<>();

    // table keeping track of frequency of the character succeeding the key
    private ST<String, int[]> followtable = new ST<>();

    // order of the Markov model
    private int order;

    // creates a Markov model of order k based on the specified text
    public MarkovModel(String text, int k) {
        order = k;
        int length = text.length();
        for (int i = 0; i < length; i++) {
            String substring; // local variable to keep the substring
            int endpt = i + k; // calculate raw endpoint
            // modifies endpoint and gives a ring string. Note: construction
            // of circular string can be done with just '<'; the use of '<=' is
            // to make updating value later easier (endpt of 0)
            if (endpt >= length) {
                endpt -= length;
                substring = text.substring(i, length) +
                        text.substring(0, endpt);
            }
            else substring = text.substring(i, i + k);

            // add new key if not previously encountered
            if (!freqtable.contains(substring)) {
                freqtable.put(substring, 0);
                followtable.put(substring, new int[ASCII]);
            }

            // update value (update of followtable is done by extracting the whole
            // value---an array, augmenting it outside the symbol table, and
            // putting it back
            freqtable.put(substring, freqtable.get(substring) + 1);
            int[] result = followtable.get(substring);
            result[text.charAt(endpt)] += 1;
            followtable.put(substring, result);
        }
    }

    // returns the order of the model (also known as k)
    public int order() {
        return order;
    }

    // returns a String representation of the model
    public String toString() {
        // followtable is the table that contains the frequency of following
        // character.
        StringBuilder result = new StringBuilder();
        for (String key : followtable) {
            result.append(key + ": ");

            // get the character frequency array
            int[] frequency = followtable.get(key);

            // for each non-zero entry, append the character and the frequency
            // trailing space is allowed
            for (int i = 0; i < ASCII; i++) {
                if (frequency[i] != 0) {
                    result.append((char) i + " " + frequency[i] + " ");
                }
            }

            // append a newline character
            result.append("\n");
        }
        // Use StringBuilder for better performance
        return result.toString();
    }

    // returns the # of times 'kgram' appeared in the input text
    public int freq(String kgram) {
        // Illegal argument exception if it is not a 'k'gram
        if (kgram.length() != order) {
            throw new IllegalArgumentException("kgram length not equal to k");
        }
        // The frequency is just 0 if the kgram does not appear at all
        if (!freqtable.contains(kgram)) {
            return 0;
        }
        // return the value for the key (frequency)
        else return freqtable.get(kgram);
    }

    // returns the # of times 'c' followed 'kgram' in the input text
    public int freq(String kgram, char c) {
        // Illegal argument exception if it is not a 'k'gram
        if (kgram.length() != order) {
            throw new IllegalArgumentException("kgram length not equal to k");
        }
        // The frequency is just 0 if the kgram does not appear at all
        if (!freqtable.contains(kgram)) {
            return 0;
        }
        // return the array element with index of the character (frequency)
        return followtable.get(kgram)[c];
    }

    // returns a random character, chosen with weight proportional to the
    // number of times each character followed 'kgram' in the input text
    public char random(String kgram) {
        // Illegal argument exception if it is not a 'k'gram
        if (kgram.length() != order) {
            throw new IllegalArgumentException("kgram length not equal to k");
        }
        // Illegal argument exception if kgram does not appear
        if (!followtable.contains(kgram)) {
            throw new IllegalArgumentException("kgram does not appear");
        }
        // Generate a random character based on given probability
        return (char) StdRandom.discrete(followtable.get(kgram));
    }

    // tests all instance methods to make sure they're working as expected
    public static void main(String[] args) {
        String text1 = "banana";
        MarkovModel model1 = new MarkovModel(text1, 2);
        StdOut.println("freq(\"an\", 'a')    = " + model1.freq("an", 'a'));
        StdOut.println("freq(\"na\", 'b')    = " + model1.freq("na", 'b'));
        StdOut.println("freq(\"na\", 'a')    = " + model1.freq("na", 'a'));
        StdOut.println("freq(\"na\")         = " + model1.freq("na"));
        StdOut.println();

        String text3 = "one fish two fish red fish blue fish";
        MarkovModel model3 = new MarkovModel(text3, 4);
        StdOut.println("freq(\"ish \", 'r') = " + model3.freq("ish ", 'r'));
        StdOut.println("freq(\"ish \", 'x') = " + model3.freq("ish ", 'x'));
        StdOut.println("freq(\"ish \")      = " + model3.freq("ish "));
        StdOut.println("freq(\"tuna\")      = " + model3.freq("tuna"));

        StdOut.println("model 1 order: " + model1.order());
        StdOut.println("model 1 random after na: " + model1.random("na"));
    }
}
