package edu.msudenver.parsesrap;

import edu.msudenver.parsesrap.codegen.JavaCodeGenerator;
import edu.msudenver.parsesrap.ir.Grammar;
import edu.msudenver.parsesrap.parser.GrammarLexer;
import edu.msudenver.parsesrap.parser.GrammarParser;
import edu.msudenver.parsesrap.parser.LexerException;
import edu.msudenver.parsesrap.parser.ParseException;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class Main {
  public static void main(String[] args) {
    try {
      run(args);
    } catch (Exception e) {
      System.err.println("Error: " + e.getMessage());
      if (args.length > 0 && args[0].equals("--debug")) {
        e.printStackTrace();
      }
      System.exit(1);
    }
  }

  private static void run(String[] args) throws IOException, LexerException, ParseException {
    String outputDir = ".";
    String grammarFile = null;

    for (int i = 0; i < args.length; i++) {
      if (args[i].equals("--output-dir") && i + 1 < args.length) {
        outputDir = args[++i];
      } else if (!args[i].startsWith("--")) {
        grammarFile = args[i];
      }
    }

    if (grammarFile == null) {
      System.err.println("Usage: parsesrap [options] <grammar-file>");
      System.err.println("Options:");
      System.err.println("  --output-dir <dir>   Output directory [default: .]");
      System.exit(1);
    }

    String grammarSource = new String(Files.readAllBytes(Paths.get(grammarFile)));
    GrammarLexer lexer = new GrammarLexer(grammarSource);
    GrammarParser parser = new GrammarParser(lexer.tokenize(), grammarFile);
    Grammar grammar = parser.parse();

    String baseName = new File(grammarFile).getName();
    baseName = baseName.substring(0, baseName.lastIndexOf('.'));

    String outputFileName = outputDir + File.separator + baseName + ".java";

    try (FileWriter out = new FileWriter(outputFileName)) {
      JavaCodeGenerator gen = new JavaCodeGenerator(out);
      gen.generate(grammar);
    }

    System.out.println("Generated: " + outputFileName);
    System.out.println(grammar.getRules().size() + " rules processed.");
  }
}
