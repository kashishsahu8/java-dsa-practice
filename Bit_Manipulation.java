import java.util.*;

public class Bit_Manipulation {
    public static void main(String args[]){
    
        //GET BIT:-
        int n= 5;
        int pos= 2;
        int bitmask= 1<<pos;

        if((bitmask & n) ==0){ //we use AND operation here
            System.out.println("bit is zero");
        } else{
            System.out.println("bit was one");
        }

        //SET BIT:-
        int a= 5;
        int pos1= 1;
        int bitmask1= 1<<pos1;

        if((bitmask1 |n)== 0){  //we use OR operation here
            System.out.println("bit is zero");
        } else{
            System.out.println("bit is one");
        }

        //CLEAR BIT:-
        int b= 5;
        int pos2= 2;
        int bitmask2= 1<<pos2;
        int notBitmask = ~(bitmask2);
        
        int newNumber = notBitmask & n;
        System.out.println(newNumber);


        //UPDATE BIT:-

        Scanner sc = new Scanner(System.in);
        int oper= sc.nextInt();
        int c= 5;
        int pos3= 1;
        
        int bitmask3 = 1<<pos3;
        if(oper ==1){
            //set
            int newNumber1 = bitmask3 | c;
            System.out.println(newNumber1);
        } else{
           //clear
           int newBitMask = ~(bitmask3);
           int newNumber1 = newBitMask & c;
           System.out.println(newNumber1);
        }       
    




    }
    
}
