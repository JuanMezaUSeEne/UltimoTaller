Juan Meza
21297106-5


El programa iniciara en la clase main, esta leera todos los archivos, 
referenciara una instancia de biblioteca (singleton) a la cual le entregara 
los datos leidos para que los procese en una funcion que llamara a un factory 
de audio que creara las subclases de cancion y episodio de podcast, mientras 
eso sucede el programa iniciara su interfaz grafica, la cual dispondra de 2 
ventanas principales, la biblioteca que sera una ventana pequeña en la esquina 
la cual contendra la lista de canciones y podcast, otra lista con playlists y 
al lado un panel de opciones para crear playlists y en que orden reproducir las canciones 

Siempre que se termine una cancion/episodio de un podcast se llamara al metodo 
de reproducir nuevamente, tomando de parametro un valor entero que sera asignado 
con el metodo señalar(ArrayList<Audio>) que este variara por polimorfismo entre 
varias estrategias que daran distinto valores,
La clase biblioteca tendra un atributo estatico que sera una instancia de las 
estrategias que implementan la interface SiguienteTrack, va a comenzar siempre 
con la estrategia normalStrat, esta se puede cambiar cuando se este reproduciendo  
una cancion en una playlist a dependiendo de que forma de reproduccion eliga el 
usuario en la interfaz grafica creando una instancia nueva cada vez que se elige 
otra estrategia, de otro modo biblioteca va a detectar cuando se este reproduciendo 
un episodio de podcast e instanciara como estrategia a PodcaStrat, o se este en la 
lista general de audio para cambiar automaticamente la estrategia a normalStrat, 

La estrategia normalstrat simplemente devolvera el indice aumentado en una unidad

La estrategia AleatorioStrat llamara a una funcion de generacion aleatoria de numero, 
que se ejecutara repetidas veces si el numero entregado es negativo o es mayor al 
largo total de la playlist que esta sonando.

Y la estrategia ExtensoaBrevestrat recorrera toda la lista, comparando cual es la 
cancion de mayor duracion de la playlist, de esta forma guardando en un vector el 
indice de las canciones desde la mas larga a la mas corta

Tanto normalStrat como ExtensoaBrevestrat dejaran de reproducir musica si ya 
recorrieron toda la playlist, mientras que AleatorioStrat sonara indefinidamente

PodcaStrat lo que hara es recorrer todos los audios y devolvera el indice del audio 
que cumpla las condiciones de: su atributo tipo sea podcast, el nombre del podcast 
coincida con el suyo, y que el numero del capitulo sea mayor por una sola unidad, 
al mismo tiempo comparara cual indice tenia el numero mas bajo en su capitulo de 
los que cumplian con las primeras 2 condiciones, para devolver ese atributo y volver 
a empezar la serie del podcast 
