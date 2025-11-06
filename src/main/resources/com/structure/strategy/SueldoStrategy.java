package resources.com.structure.strategy;

import resources.com.structure.model.Empleado;
import resources.com.structure.model.Nomina;

public class SueldoStrategy implements CalculadoraDeSueldos {
    private final Nomina nomina = new Nomina();

    @Override
    public double sueldoBase(Empleado empleado ) {
        return nomina.sueldo(empleado);
    }
}
