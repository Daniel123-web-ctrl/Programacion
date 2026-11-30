package ejerciciosprincipiante;


/* Crea una clase CuentaBancaria con titular, saldo y estado de la cuenta.
 Implementa métodos para depositar,
 retirar y consultar el saldo. No se puede retirar una cantidad mayor al
  saldo disponible ni depositar cantidades negativas.*/


  public  class CuentaBancaria {


    private  String titular;
    private  double saldo;
    private  String estadoCuenta;

    public CuentaBancaria(String titular, double saldo,String estadoCuenta){
        this.titular=titular;
        this.saldo=saldo;
        this.estadoCuenta=estadoCuenta;
    }



    public double depositar(double deposito){
        return saldo=saldo + deposito;
    }

     public double retirar(double retiro){
        return  saldo=saldo-retiro;
    }

     public String consultarSaldo(){
        StringBuilder informacion = new StringBuilder();
        informacion.append(String.format(" TITULAR %s%n" +
                       " SALDO %.2f%n" +
                        "ESTADO DE CUENTA%s",titular,saldo,estadoCuenta));
        return informacion.toString();





    }




    public String getTitular() {
        return titular;
    }
    public void setTitular(String titular) {
        this.titular = titular;
    }
    public double getSaldo() {
        return saldo;
    }
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
    public String getEstadoCuenta() {
        return estadoCuenta;
    }
    public void setEstadoCuenta(String estadoCuenta) {
        this.estadoCuenta = estadoCuenta;
    }
    
    
  
    
  }


