package cs3310_assignment2;

/**************************************************************/
/* Hung Anh Ho                                                */
/* Login ID: 018189015                                        */
/* CS 3310, Spring 2026                                       */
/* Programming Assignment 2                                   */
/* Find and display all anagram groups in a word-list file    */
/**************************************************************/

import java.util.Scanner;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Prog2 {
	 // Decorators
    private static String Decorator = "\t=============================================================================================================================";
    private static String Decorator2 = "\t=====================================================================";

    /**************************************************************/
    /* Method: WriteOutput */
    /* Purpose: Write a line to both the console and output file */
    /* Parameters: */
    /* String Line - the text to output */
    /* PrintWriter Out - open writer targeting output.txt */
    /* Returns: void */
    /**************************************************************/
    public static void WriteOutput(String Line, PrintWriter Out) {
        System.out.println(Line);
        Out.println(Line);
    }

    /**************************************************************/
    /* Method: main */
    /* Purpose: Entry point - display banner, then run menu loop */
    /* Parameters: */
    /* String[] args - unused */
    /* Returns: void */
    /**************************************************************/
    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);

        // Banner
        System.out.println();
        System.out.println("\tCS 3310 - Programming Assignment 2");
        System.out.println("\tAnagram Finder by Hung Anh Ho (3-23-2026)");
        System.out.println(Decorator);
        System.out.println();
        System.out.println(
                "\tAn anagram is a word or phrase formed by rearranging the letters of another word or phrase.");
        System.out.println("\tFor example, \"eat\", \"ate\", and \"tea\" are all anagrams of one another.");
        System.out.println("\tAnagram detection is case-insensitive (e.g., \"Elvis\" and \"lives\" match).");
        System.out.println();
        System.out.println(Decorator);
        System.out.println();

        // Menu loop
        do {
            int Option = Input.getInteger("\n\tEnter your option:"
                    + "\n\t 1. Find anagrams in a file"
                    + "\n\t 2. Exit"
                    + "\n\n\tEnter your option: ");
            switch (Option) {
                case 1: {
                    Option1();

                    // Pause
                    System.out.println("\n\n\t...Press Enter to continue...");
                    keyboard.nextLine();
                    break;
                }
                case 2:
                    System.out.println("\n\tGoodbye!");
                    keyboard.close();
                    System.exit(0);
                    break;
            }
        } while (true);
    }

    /**************************************************************/
    /* Method: Option1 */
    /* Purpose: Prompt for a word-list filename, read the file, */
    /* find all anagram groups, and print the results */
    /* Parameters: */
    /* void */
    /* Returns: void */
    /**************************************************************/
    public static void Option1() {
        // Prompt for filename and verify it exists
        String FileName = Input.getString("\n\tEnter a file name (e.g. words.txt): ");

        File ReadFile = new File(FileName);

        while (!ReadFile.exists()) {
            System.out.println("\tThe file \"" + FileName + "\" is not found.");
            FileName = Input.getString("\tEnter the correct file name: ");
            ReadFile = new File(FileName);
        }

        // Read all words from the file
        ArrayList<String> WordList = new ArrayList<String>();

        try (Scanner Text = new Scanner(ReadFile)) {
            while (Text.hasNextLine()) {
                String Line = Text.nextLine().trim();
                if (!Line.isEmpty())
                    WordList.add(Line);
            }
        } catch (FileNotFoundException Ex) {
            System.out.println("\tERROR: Unable to read file \"" + FileName + "\". Program is terminated.");
            return;
        }

        // Open output file writer
        PrintWriter Out = null;
        String OutputFile = "output.txt";

        try {
            Out = new PrintWriter(new FileWriter(OutputFile));
        } catch (IOException Ex) {
            System.out.println("\tERROR: Unable to create output file \"" + OutputFile + "\". Program is terminated.");
            return;
        }

        // Write header info to console and file
        WriteOutput("", Out);
        WriteOutput("\tFile loaded: " + FileName, Out);
        WriteOutput("\tTotal words read: " + WordList.size(), Out);
        WriteOutput("", Out);

        // Find all anagram groups using the presorting technique
        HashMap<String, ArrayList<String>> AnagramMap = FindAnagrams(WordList);

        // Write the detected anagram sets
        WriteOutput("\tAnagram Sets Found:", Out);
        WriteOutput(Decorator2, Out);
        WriteOutput("", Out);

        int GroupCount = PrintAnagrams(AnagramMap, Out);

        // Write summary
        WriteOutput("", Out);
        WriteOutput(Decorator2, Out);
        WriteOutput("\tTotal words read: " + WordList.size(), Out);
        WriteOutput("\tTotal anagram sets found: " + GroupCount, Out);

        // Find and print the largest anagram group
        ArrayList<String> LargestGroup = new ArrayList<String>();
        for (ArrayList<String> Group : AnagramMap.values()) {
            if (Group.size() >= 2 && Group.size() > LargestGroup.size())
                LargestGroup = Group;
        }
        if (!LargestGroup.isEmpty()) {
            StringBuilder LargestLine = new StringBuilder("\tLargest anagram set (" + LargestGroup.size() + " words): ");
            for (int I = 0; I < LargestGroup.size(); I++) {
                if (I > 0)
                    LargestLine.append(", ");
                LargestLine.append(LargestGroup.get(I));
            }
            WriteOutput(LargestLine.toString(), Out);
        }

        WriteOutput("", Out);
        WriteOutput(Decorator, Out);

        // Close the output file
        Out.close();
        System.out.println("\n\tOutput written to \"" + OutputFile + "\".");
    }

    /**************************************************************/
    /* Method: ComputeKey */
    /* Purpose: Compute the canonical key for a word by */
    /* converting to lowercase and sorting its characters. */
    /* Words that produce the same key are anagrams. */
    /* Parameters: */
    /* String Word - the word to reduce to a canonical key */
    /* Returns: String - sorted lowercase character string */
    /**************************************************************/
    public static String ComputeKey(String Word) {
    	char[] Chars = Word.toLowerCase().replaceAll("[^a-z]", "").toCharArray();
        Arrays.sort(Chars);
        return new String(Chars);
    }

    /**************************************************************/
    /* Method: FindAnagrams */
    /* Purpose: Group words into anagram sets using presorting. */
    /* Each word is mapped to a canonical key; words sharing */
    /* a key are anagrams of each other. */
    /* Parameters: */
    /* ArrayList<String> WordList - all words read from file */
    /* Returns: HashMap mapping canonical key to list of words */
    /**************************************************************/
    public static HashMap<String, ArrayList<String>> FindAnagrams(ArrayList<String> WordList) {
        HashMap<String, ArrayList<String>> AnagramMap = new HashMap<String, ArrayList<String>>();

        for (String Word : WordList) {
            // Canonical key: sort the lowercase characters of this word
            String Key = ComputeKey(Word);

            // Create a new group for this key if one does not yet exist
            if (!AnagramMap.containsKey(Key))
                AnagramMap.put(Key, new ArrayList<String>());

            AnagramMap.get(Key).add(Word);
        }

        return AnagramMap;
    }

    /**************************************************************/
    /* Method: PrintAnagrams */
    /* Purpose: Print every anagram set with two or more members */
    /* and return the count of such sets */
    /* Parameters: */
    /* HashMap<String, ArrayList<String>> AnagramMap */
    /* Returns: int - number of anagram groups printed */
    /**************************************************************/
    public static int PrintAnagrams(HashMap<String, ArrayList<String>> AnagramMap, PrintWriter Out) {
        int GroupCount = 0;

        // Sort the groups for consistent output
        ArrayList<ArrayList<String>> Groups = new ArrayList<ArrayList<String>>(AnagramMap.values());
        Collections.sort(Groups, (A, B) -> A.get(0).compareToIgnoreCase(B.get(0)));

        for (ArrayList<String> Group : Groups) {
            if (Group.size() >= 2) {
                GroupCount++;

                // Build the full group line then write it once
                StringBuilder Line = new StringBuilder("\tGroup " + GroupCount + ": ");

                for (int I = 0; I < Group.size(); I++) {
                    if (I > 0)
                        Line.append(", ");

                    Line.append(Group.get(I));
                }
                WriteOutput(Line.toString(), Out);
            }
        }

        return GroupCount;
    }
}
