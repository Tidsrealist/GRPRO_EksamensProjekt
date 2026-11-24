import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.simulator.Bear;
import itumulator.simulator.Burrow;
import itumulator.simulator.Grass;
import itumulator.simulator.Rabbit;
import itumulator.world.IO.InputParser;
import itumulator.world.IO.WorldInfo;
import itumulator.world.IO.WorldSetup;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

public class Main {

    static void main(String[] args) {
        String week = "week-2"; //Indtast uge navn
        String fileName = "t2-5a"; //Indtast fil navn

        String filePath = "resources\\data\\"+week+"\\"+fileName+".txt";
        InputParser.fileHandler(filePath);
        //fileHandler(filePath); //kører 
    }
}