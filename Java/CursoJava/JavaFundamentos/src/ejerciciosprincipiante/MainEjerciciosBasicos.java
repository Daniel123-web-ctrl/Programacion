
package ejerciciosprincipiante;
import java.util.*;


public class MainEjerciciosBasicos {


 public static void main(String[] args) {
    
Scanner lector= new Scanner(System.in);


int opcion=0;
double deposito,retiro;
String nombre,estado;


CuentaBancaria trabajador1=new CuentaBancaria("JOSE", 500, "Activo");
CuentaBancaria trabajador2=new CuentaBancaria("DANIEL", 1000, "Inactico");
CuentaBancaria trabajador3=new CuentaBancaria("ENRIQUE", 1500, "Activo");

System.out.println("""
    SELECCIONES UNA OPCION SEGUN LA CUENTA
    1. JOSE
    2. DANIEL
    3. ENRIQUE
""");
opcion=lector.nextInt();

switch (opcion) {
    case 1:trabajador1.consultarSaldo();
        
        break;
    case 2:
        
        break;
    case 3:
        
        break;
    default:
        break;
}


































 }
 }
    
