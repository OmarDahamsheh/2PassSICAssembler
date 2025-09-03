import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Pass2Assembler {
    Pass1Assembler obj = new Pass1Assembler();
    private final HashMap<String, Integer> SYMTAB=new HashMap<>();
    private final HashMap<String, Integer> OPTAB = new HashMap<>();
    private int startingAdd = 0;
    private int currentAdd = 0;
//    List<String> textRecords = new ArrayList<>();


    public Pass2Assembler() {
//        this.SYMTAB = obj.SYMTAB;
        symbolTable();
        OpCodeID();
    }


    private void OpCodeID() {
        //fill the opcode :
        OPTAB.put("ADD", 0x18);
        OPTAB.put("ADDF", 0x58);
        OPTAB.put("ADDR", 0x90);
        OPTAB.put("AND", 0x40);
        OPTAB.put("CLEAR", 0xB4);
        OPTAB.put("COMP", 0x28);
        OPTAB.put("COMPF", 0x88);
        OPTAB.put("COMPR", 0xA0);
        OPTAB.put("DIV", 0x24);
        OPTAB.put("DIVF", 0x64);
        OPTAB.put("DIVR", 0x9C);
        OPTAB.put("FIX", 0xC4);
        OPTAB.put("FLOAT", 0xC0);
        OPTAB.put("HIO", 0xF4);
        OPTAB.put("J", 0x3C);
        OPTAB.put("JEQ", 0x30);
        OPTAB.put("JGT", 0x34);
        OPTAB.put("JLT", 0x38);
        OPTAB.put("JSUB", 0x48);
        OPTAB.put("LDA", 0x00);
        OPTAB.put("LDB", 0x68);
        OPTAB.put("LDCH", 0x50);
        OPTAB.put("LDF", 0x70);
        OPTAB.put("LDL", 0x08);
        OPTAB.put("LDS", 0x6C);
        OPTAB.put("LDT", 0x74);
        OPTAB.put("LDX", 0x04);
        OPTAB.put("LPS", 0xD0);
        OPTAB.put("MUL", 0x20);

// From second image
        OPTAB.put("MULF", 0x60);
        OPTAB.put("MULR", 0x98);
        OPTAB.put("NORM", 0xC8);
        OPTAB.put("OR", 0x44);
        OPTAB.put("RD", 0xD8);
        OPTAB.put("RMO", 0xAC);
        OPTAB.put("RSUB", 0x4C);
        OPTAB.put("SHIFTL", 0xA4);
        OPTAB.put("SHIFTR", 0xA8);
        OPTAB.put("SIO", 0xF0);
        OPTAB.put("SSK", 0xEC);
        OPTAB.put("STA", 0x0C);
        OPTAB.put("STB", 0x78);
        OPTAB.put("STCH", 0x54);
        OPTAB.put("STF", 0x80);
        OPTAB.put("STI", 0xD4);
        OPTAB.put("STL", 0x14);
        OPTAB.put("STS", 0x7C);
        OPTAB.put("STSW", 0xE8);
        OPTAB.put("STT", 0x84);
        OPTAB.put("STX", 0x10);
        OPTAB.put("SUB", 0x1C);
        OPTAB.put("SUBF", 0x5C);

// From third image
        OPTAB.put("SUBROUTINE", 0x94);
        OPTAB.put("SVC", 0xB0);
        OPTAB.put("TD", 0xE0);
        OPTAB.put("TIO", 0xF8);
        OPTAB.put("TIX", 0x2C);
        OPTAB.put("TIXR", 0xB8);
        OPTAB.put("WD", 0xDC);
    }

    public void symbolTable() {
        try (BufferedReader br = new BufferedReader(new FileReader("symtab.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                if (parts.length >= 2) {
                    String symbol = parts[0];
                    String address = parts[1];
                    SYMTAB.put(symbol, Integer.parseInt(address, 16));
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void executePass2(String intermediateFile, String objectFile, String listingFile, int progLength) throws IOException {
//        loadSymbolTable("symtab.txt");

        try (BufferedReader intermediateReader = new BufferedReader(new FileReader(intermediateFile));
             BufferedWriter objectWriter = new BufferedWriter(new FileWriter(objectFile));
             BufferedWriter listingWriter = new BufferedWriter(new FileWriter(listingFile));) {


            String line = intermediateReader.readLine(); //read first input line (from intermediate file) **

            //START Condition
            String headerLabel = null;
            if (line != null) {
                String[] parts = line.split("\\s+");
                if (parts[2].equals("START")) {
                    startingAdd = Integer.parseInt(parts[3]);
                    currentAdd = startingAdd;
                    headerLabel = parts[1];
                    listingWriter.write(String.format("%04X %s %s %s\n", Integer.parseInt(parts[0], 16), parts[1], parts[2], parts[3]));
                    listingWriter.write("\n");
                    line = intermediateReader.readLine();
                }
            }

            String[] parts = line.split("\\s+");
            //To insert header record
            String headerRecord = "H" + "^" + headerLabel + "^" + String.format("%04X", startingAdd) + "^" + String.format("%04X", progLength);
            objectWriter.write(headerRecord + "\n");


            String textRecord = ""; //initialize text record **

//        String loc=startingAdd+"";
            String loc = null;
            String label = null;
            String opcode = null;
            String operand = null;

            if (parts.length == 2) {
                loc = parts[0];
                opcode = parts[1];
            } else if (parts.length == 3) {
                if (OPTAB.containsKey(parts[2])) {
                    loc = parts[0];
                    label = parts[1];
                    opcode = parts[2];
                } else {
                    loc = parts[0];
                    opcode = parts[1];
                    operand = parts[2];
                }
            } else {
                loc = parts[0];
                label = parts[1];
                opcode = parts[2];
                operand = parts[3];
            }


            int textRecLength = 0;
            String startAdd=loc;
            while (!opcode.equals("END")) {
                int operandAdd;
                String objectCode = "";
                if (line == null);
                else if ((line.trim().isEmpty() || !line.startsWith("."))) {

                    //search OPTAB for OPCODE
                    if (OPTAB.containsKey(opcode)) {
                        if (operand != null) { //symbol in OPERAND
                            if (SYMTAB.containsKey(operand)) { // search SYMTAB for OPERAND
                                operandAdd = SYMTAB.get(operand); //Store symbol value as operand address
                            } else {
                                operandAdd = 0;   //Store 0 as operand address
                                System.err.println("Undefined symbol " + operand); //Set error flag
                            }
                        } else {
                            operandAdd = 0;
                        }
                        int obj=((OPTAB.get(opcode) << 16) | (operandAdd & 0xFFFF));
//                        objectCode = OPTAB.get(opcode) + operandAdd + "";
                        objectCode=String.format("%06X",obj); //Always 6 hex digits.

                    } else if (opcode.equals("BYTE")) {//OPCODE =BYTE or WORD
                        if (operand.startsWith("C") && operand.endsWith("'")) {
                            //add ASSCI CODE method
                            String chars = operand.substring(2, operand.length() - 1);
                            StringBuilder asciiHex = new StringBuilder();
                            for (char c : chars.toCharArray()) {
                                asciiHex.append(String.format("%02X", (int) c)); // convert char to ASCII hex
                            }
                            objectCode = asciiHex.toString();
                        }
                        else if (operand.startsWith("X")) {
//                        objectCode=operand;//Convert it to 6 digits.
                            String hexValue = operand.substring(2, operand.length() - 1);
                            objectCode = String.format("%06X", Integer.parseInt(hexValue, 16));
                        }
                        else System.err.println("not a correct BYTE definition");
                    } else if (opcode.equals("WORD")) {
//                    objectCode=operand;//convert it to HEXA then to 6 digits.
                        int value = Integer.parseInt(operand);
                        objectCode = String.format("%06X", value);
                    }
                    else if((opcode.equals("RESW") || opcode.equals("RESB")) && !textRecord.equals("")){
                        textRecord = "T ^" +startAdd+" ^ "+ String.format("%02X", textRecLength) + " ^ " + textRecord;
                        objectWriter.write(textRecord + "\n"); //write text record to object program
                        textRecord = ""; //initialize new text record
                        startAdd=loc;
                        textRecLength = 0;
                    }
                    else System.err.println("undefined opcode "+opcode);

                    if (textRecLength + 3 > 30) { //if object code will not fit into the currentText Record
//                        String lengthHex = String.format("%04X", textRecLength);// convert length to 2-digit HEX
                        textRecord = "T ^" +startAdd+" ^ "+ String.format("%02X", textRecLength) + " ^ " + textRecord;
                        objectWriter.write(textRecord + "\n"); //write text record to object program
                        textRecord = ""; //initialize new text record
                        startAdd=loc;
                        textRecLength = 0;
                    }

                    if((!opcode.equals("RESW") && !opcode.equals("RESB"))) {
                        textRecLength += 3;
                        textRecord += objectCode + " ^ "; //HERE}
                    }}

                listingWriter.write(line + " " + objectCode + "\n"); //write listing line
                line = intermediateReader.readLine(); //HERE
                //read next input line.

                if (line != null) {
                    parts = line.split("\\s+");
                }
                if (parts.length == 2) {
                    loc = parts[0];
                    opcode = parts[1];
                } else if (parts.length == 3) {
                    if (OPTAB.containsKey(parts[2])) {
                        loc = parts[0];
                        label = parts[1];
                        opcode = parts[2];
                    } else {
                        loc = parts[0];
                        opcode = parts[1];
                        operand = parts[2];
                    }
                } else if (parts.length == 4) {
                    loc = parts[0];
                    label = parts[1];
                    opcode = parts[2];
                    operand = parts[3];
                }
            }

            textRecord = "T ^" + startAdd + " ^ " + textRecLength + " ^" + textRecord;//write last Text record to object program.
//                objectWriter.write(textRecord);


            listingWriter.write(line);//write last listing line

            print();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void print() {
        for (Map.Entry<String, Integer> entry : SYMTAB.entrySet()) {
            System.out.println(entry);
        }
    }
}

//

//javac Pass1Assembler.java Pass2Assembler.java
//java Pass1Assembler input.asm intermediate.txt
//java Pass2Assembler intermediate.txt objectFile.obj listingFile.txt




