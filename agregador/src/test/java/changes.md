## Coleccion 

### Problema:

- Lo que estaba pasando antes es que en coleccion teniamos el campo de algoritmoConsenso como una entidad @transient, por lo cual nunca se estaba persistiendo en la base de datos. Entonces siempre que se hacia un fetch de una coleccion, el campo algoritmoConsenso venia nulo.

### Solución implementada:

- Se agrega el campo nombreAlgoritmoConsenso en Coleccion y ColeccionOutputDTO para almacenar el nombre del algoritmo de consenso como String.
- Se actualizan los mappers ColeccionMapper para manejar el nuevo campo nombreAlgoritmoConsenso.


### Problema:
- Los criterios de pertenencia (creo) que se persisten correctamente, pero al traer la coleccion no se muestra el criterio de pertenencia en texto legible ya que es muy complejo convertir el objeto Criterio a texto legible debido a los multiples hilos de las operaciones asincronicas de Hibernate, Flux, Mono, etc. 
- Una solución es cambiar criterioDePertenencia como FETCH.EAGER, que igual no soluciona el problema y además rompe con la idea de lo que hicimos (además de que puede traer problemas de performance). 


