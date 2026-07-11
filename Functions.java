import java.util.*;

public class Functions{

    //PRINT NAME IN A FUNCTION:-
    // public static void printName(String name){
    //     System.out.println(name);
    //     return;
    // }

    // public static void main(String [] args){
    //     Scanner sc = new Scanner(System.in);
    //     String name =sc.next();

    //     printName(name);
    // }

    //FUNCTION TO ADD 2 NUMBERS AND RETURN SUM:-
    // public static int calculateSum(int a , int b){
    //     int sum = a+b;
    //     return sum;

    // }
    // public static void main(String[] args){
    //     Scanner sc = new Scanner(System.in);
    //     int a = sc.nextInt();
    //     int b = sc.nextInt();

    //     int sum = calculateSum(a,b);
    //     System.out.println("Sum of 2 no.s is: "+sum);
    // }

    //FUNCTION TO MULTIPLY 2 NUMBERS AND RETURN THE PRODUCT:-
    // public static int calculateProduct(int a, int b){
    //     int product = a*b;
    //     return product;
    // }

    // public static void main(String[] args){
    //     Scanner sc = new Scanner(System.in);
    //     int a = sc.nextInt();
    //     int b = sc.nextInt();
    //     int product = calculateProduct(a, b);
    //     System.out.println("PRODUCT OF 2NO.S IS: "+a*b);
    // }


    //FACTORIAL:-
    public static void printFactorial(int n){
        //loop
        if(n<0){
            System.out.println("Invalid Number");
            return;
        }
        int factorial= 1;
        for(int i= n; i>=1; i--){
            factorial = factorial* i;
        }
        System.out.println(factorial);
        return;
    }
    
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        printFactorial(n);
    }







}


