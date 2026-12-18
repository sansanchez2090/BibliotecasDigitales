// Generado a partir de data/*.csv. Solo para el modo de datos de ejemplo (src/api/ejemplo).
// Se borra cuando el frontend se conecte al backend.

export interface LibroEjemplo {
  id: number
  titulo: string
  autor: string
  genero: string
  anio: number
  paginas: number
  sinopsis: string
}

export interface SedeEjemplo {
  id: number
  nombre: string
  direccion: string
  horario: string
  latitud: number
  longitud: number
}

export interface EjemplarEjemplo {
  id: number
  libroId: number
  sedeId: number
  estado: 'disponible' | 'prestado'
  fechaDevolucion: string | null
}

export const LIBROS: readonly LibroEjemplo[] = [
  { id: 1, titulo: "Cien años de soledad", autor: "Gabriel García Márquez", genero: "Novela", anio: 1967, paginas: 471, sinopsis: "La historia de siete generaciones de la familia Buendía en Macondo, un pueblo donde lo cotidiano y lo fantástico conviven entre guerras civiles y amores imposibles." },
  { id: 2, titulo: "El amor en los tiempos del cólera", autor: "Gabriel García Márquez", genero: "Novela", anio: 1985, paginas: 464, sinopsis: "Florentino Ariza espera más de cincuenta años para volver a declararle su amor a Fermina Daza, en una ciudad del Caribe colombiano." },
  { id: 3, titulo: "Crónica de una muerte anunciada", autor: "Gabriel García Márquez", genero: "Novela", anio: 1981, paginas: 122, sinopsis: "Reconstrucción del asesinato de Santiago Nasar, una muerte que todo el pueblo sabía que iba a ocurrir y nadie evitó." },
  { id: 4, titulo: "La vorágine", autor: "José Eustasio Rivera", genero: "Novela", anio: 1924, paginas: 320, sinopsis: "Arturo Cova huye con Alicia hacia los llanos y la selva, donde descubre la explotación y la violencia de las caucherías." },
  { id: 5, titulo: "María", autor: "Jorge Isaacs", genero: "Novela", anio: 1867, paginas: 352, sinopsis: "El amor de Efraín y María en una hacienda del Valle del Cauca del siglo XIX, marcado por la enfermedad de ella." },
  { id: 6, titulo: "Delirio", autor: "Laura Restrepo", genero: "Novela", anio: 2004, paginas: 336, sinopsis: "Un hombre vuelve a casa y encuentra a su esposa en una crisis de locura; para entenderla, reconstruye su pasado familiar en la Bogotá de los años del narcotráfico." },
  { id: 7, titulo: "El olvido que seremos", autor: "Héctor Abad Faciolince", genero: "Memorias", anio: 2006, paginas: 272, sinopsis: "El autor recuerda a su padre, un médico defensor de los derechos humanos asesinado en Medellín en 1987, en medio de la violencia política del país." },
  { id: 8, titulo: "La casa grande", autor: "Álvaro Cepeda Samudio", genero: "Novela", anio: 1962, paginas: 192, sinopsis: "Una familia de la zona bananera del Caribe colombiano y la violencia de la masacre de los trabajadores en huelga de 1928." },
  { id: 9, titulo: "Rosario Tijeras", autor: "Jorge Franco", genero: "Novela", anio: 1999, paginas: 208, sinopsis: "Retrato de una joven sicaria en la Medellín violenta de los años del narcotráfico, contado por uno de los dos amigos que la aman." },
  { id: 10, titulo: "Los ejércitos", autor: "Evelio Rosero", genero: "Novela", anio: 2007, paginas: 204, sinopsis: "Un maestro jubilado recorre su pueblo mientras la guerrilla, los paramilitares y el ejército se lo disputan y la violencia se lleva a sus vecinos." },
  { id: 11, titulo: "Pedro Páramo", autor: "Juan Rulfo", genero: "Novela", anio: 1955, paginas: 128, sinopsis: "Juan Preciado llega a Comala a buscar a su padre y encuentra un pueblo habitado por las voces de los muertos." },
  { id: 12, titulo: "Ficciones", autor: "Jorge Luis Borges", genero: "Cuentos", anio: 1944, paginas: 200, sinopsis: "Cuentos sobre laberintos, espejos y una biblioteca infinita, entre la filosofía y la fantasía." },
  { id: 13, titulo: "Rayuela", autor: "Julio Cortázar", genero: "Novela", anio: 1963, paginas: 600, sinopsis: "Una novela que puede leerse en distinto orden y que sigue a Horacio Oliveira entre París y Buenos Aires." },
  { id: 14, titulo: "La ciudad y los perros", autor: "Mario Vargas Llosa", genero: "Novela", anio: 1963, paginas: 448, sinopsis: "La vida violenta de un grupo de cadetes en un colegio militar de Lima." },
  { id: 15, titulo: "La casa de los espíritus", autor: "Isabel Allende", genero: "Novela", anio: 1982, paginas: 496, sinopsis: "Cuatro generaciones de la familia Trueba en un país sudamericano, desde comienzos del siglo XX hasta un golpe militar." },
  { id: 16, titulo: "El túnel", autor: "Ernesto Sabato", genero: "Novela", anio: 1948, paginas: 160, sinopsis: "El pintor Juan Pablo Castel confiesa desde la cárcel por qué mató a María Iribarne." },
  { id: 17, titulo: "Fahrenheit 451", autor: "Ray Bradbury", genero: "Ciencia ficción", anio: 1953, paginas: 192, sinopsis: "En un futuro donde los libros están prohibidos, un bombero encargado de quemarlos empieza a leerlos a escondidas." },
  { id: 18, titulo: "Un mundo feliz", autor: "Aldous Huxley", genero: "Ciencia ficción", anio: 1932, paginas: 256, sinopsis: "Una sociedad futura controla a las personas desde antes de nacer, con condicionamiento y una droga que garantiza la felicidad." },
  { id: 19, titulo: "1984", autor: "George Orwell", genero: "Ciencia ficción", anio: 1949, paginas: 352, sinopsis: "En un Estado que vigila cada paso de sus ciudadanos, Winston Smith intenta pensar por su cuenta." },
  { id: 20, titulo: "El principito", autor: "Antoine de Saint-Exupéry", genero: "Infantil", anio: 1943, paginas: 96, sinopsis: "Un piloto perdido en el desierto conoce a un niño que viene de otro planeta y le cuenta sus viajes." },
  { id: 21, titulo: "Frankenstein", autor: "Mary Shelley", genero: "Terror", anio: 1818, paginas: 280, sinopsis: "Un científico da vida a una criatura hecha con partes de cadáveres y luego la abandona." },
  { id: 22, titulo: "El viejo y el mar", autor: "Ernest Hemingway", genero: "Novela", anio: 1952, paginas: 128, sinopsis: "Novela corta sobre un viejo pescador cubano que lucha durante días contra un pez enorme en el mar." },
  { id: 23, titulo: "Sapiens: de animales a dioses", autor: "Yuval Noah Harari", genero: "Ensayo", anio: 2011, paginas: 496, sinopsis: "Un recorrido por la historia de la humanidad, desde los primeros humanos hasta la revolución científica." },
  { id: 24, titulo: "Breve historia del tiempo", autor: "Stephen Hawking", genero: "Divulgación científica", anio: 1988, paginas: 256, sinopsis: "Una explicación para lectores sin formación técnica del origen del universo, los agujeros negros y el tiempo." },
]

export const SEDES: readonly SedeEjemplo[] = [
  { id: 1, nombre: "Sede Chapinero", direccion: "Calle 61 # 9-41", horario: "Lun a Sáb 8:00-20:00; Dom 10:00-16:00", latitud: 4.6489, longitud: -74.0636 },
  { id: 2, nombre: "Sede Usaquén", direccion: "Carrera 6 # 119-12", horario: "Lun a Sáb 9:00-19:00; Dom 10:00-16:00", latitud: 4.6953, longitud: -74.0315 },
  { id: 3, nombre: "Sede Suba", direccion: "Calle 145 # 91-19", horario: "Lun a Vie 8:00-19:00; Sáb 9:00-15:00", latitud: 4.7413, longitud: -74.0841 },
  { id: 4, nombre: "Sede Kennedy", direccion: "Carrera 78 # 38-10 Sur", horario: "Lun a Sáb 8:00-19:00", latitud: 4.6198, longitud: -74.1526 },
  { id: 5, nombre: "Sede Teusaquillo", direccion: "Carrera 24 # 40-55", horario: "Lun a Sáb 8:00-20:00; Dom 10:00-17:00", latitud: 4.6292, longitud: -74.0738 },
  { id: 6, nombre: "Sede La Candelaria", direccion: "Calle 12 # 4-31", horario: "Lun a Vie 9:00-18:00; Sáb 9:00-14:00", latitud: 4.5978, longitud: -74.0717 },
]

export const EJEMPLARES: readonly EjemplarEjemplo[] = [
  { id: 1, libroId: 1, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 2, libroId: 1, sedeId: 2, estado: "prestado", fechaDevolucion: "2027-01-12" },
  { id: 3, libroId: 1, sedeId: 3, estado: "disponible", fechaDevolucion: null },
  { id: 4, libroId: 1, sedeId: 4, estado: "disponible", fechaDevolucion: null },
  { id: 5, libroId: 1, sedeId: 6, estado: "prestado", fechaDevolucion: "2027-01-20" },
  { id: 6, libroId: 2, sedeId: 1, estado: "prestado", fechaDevolucion: "2027-01-09" },
  { id: 7, libroId: 2, sedeId: 2, estado: "disponible", fechaDevolucion: null },
  { id: 8, libroId: 2, sedeId: 5, estado: "disponible", fechaDevolucion: null },
  { id: 9, libroId: 2, sedeId: 6, estado: "disponible", fechaDevolucion: null },
  { id: 10, libroId: 3, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 11, libroId: 3, sedeId: 3, estado: "prestado", fechaDevolucion: "2027-01-15" },
  { id: 12, libroId: 3, sedeId: 4, estado: "disponible", fechaDevolucion: null },
  { id: 13, libroId: 3, sedeId: 5, estado: "prestado", fechaDevolucion: "2027-01-22" },
  { id: 14, libroId: 4, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 15, libroId: 4, sedeId: 6, estado: "disponible", fechaDevolucion: null },
  { id: 16, libroId: 5, sedeId: 2, estado: "disponible", fechaDevolucion: null },
  { id: 17, libroId: 5, sedeId: 4, estado: "prestado", fechaDevolucion: "2027-01-18" },
  { id: 18, libroId: 6, sedeId: 1, estado: "prestado", fechaDevolucion: "2027-01-11" },
  { id: 19, libroId: 6, sedeId: 5, estado: "disponible", fechaDevolucion: null },
  { id: 20, libroId: 7, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 21, libroId: 7, sedeId: 2, estado: "disponible", fechaDevolucion: null },
  { id: 22, libroId: 7, sedeId: 3, estado: "prestado", fechaDevolucion: "2027-01-14" },
  { id: 23, libroId: 8, sedeId: 6, estado: "disponible", fechaDevolucion: null },
  { id: 24, libroId: 9, sedeId: 3, estado: "disponible", fechaDevolucion: null },
  { id: 25, libroId: 9, sedeId: 4, estado: "disponible", fechaDevolucion: null },
  { id: 26, libroId: 10, sedeId: 5, estado: "disponible", fechaDevolucion: null },
  { id: 27, libroId: 10, sedeId: 6, estado: "prestado", fechaDevolucion: "2027-01-25" },
  { id: 28, libroId: 11, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 29, libroId: 11, sedeId: 5, estado: "disponible", fechaDevolucion: null },
  { id: 30, libroId: 12, sedeId: 2, estado: "prestado", fechaDevolucion: "2027-01-10" },
  { id: 31, libroId: 12, sedeId: 6, estado: "disponible", fechaDevolucion: null },
  { id: 32, libroId: 13, sedeId: 5, estado: "disponible", fechaDevolucion: null },
  { id: 33, libroId: 14, sedeId: 4, estado: "disponible", fechaDevolucion: null },
  { id: 34, libroId: 15, sedeId: 2, estado: "disponible", fechaDevolucion: null },
  { id: 35, libroId: 15, sedeId: 3, estado: "disponible", fechaDevolucion: null },
  { id: 36, libroId: 16, sedeId: 1, estado: "prestado", fechaDevolucion: "2027-01-16" },
  { id: 37, libroId: 17, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 38, libroId: 17, sedeId: 3, estado: "disponible", fechaDevolucion: null },
  { id: 39, libroId: 17, sedeId: 4, estado: "prestado", fechaDevolucion: "2027-01-13" },
  { id: 40, libroId: 18, sedeId: 2, estado: "disponible", fechaDevolucion: null },
  { id: 41, libroId: 19, sedeId: 1, estado: "disponible", fechaDevolucion: null },
  { id: 42, libroId: 19, sedeId: 4, estado: "disponible", fechaDevolucion: null },
  { id: 43, libroId: 19, sedeId: 5, estado: "prestado", fechaDevolucion: "2027-01-19" },
  { id: 44, libroId: 20, sedeId: 2, estado: "disponible", fechaDevolucion: null },
  { id: 45, libroId: 20, sedeId: 3, estado: "disponible", fechaDevolucion: null },
  { id: 46, libroId: 20, sedeId: 4, estado: "disponible", fechaDevolucion: null },
  { id: 47, libroId: 20, sedeId: 6, estado: "disponible", fechaDevolucion: null },
  { id: 48, libroId: 21, sedeId: 5, estado: "disponible", fechaDevolucion: null },
  { id: 49, libroId: 22, sedeId: 3, estado: "disponible", fechaDevolucion: null },
  { id: 50, libroId: 22, sedeId: 6, estado: "disponible", fechaDevolucion: null },
  { id: 51, libroId: 23, sedeId: 1, estado: "prestado", fechaDevolucion: "2027-01-21" },
  { id: 52, libroId: 23, sedeId: 2, estado: "disponible", fechaDevolucion: null },
]
