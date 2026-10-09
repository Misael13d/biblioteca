import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-welcome',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.css']
})
export class WelcomeComponent implements OnInit {

  usuarioConectado: string = 'Invitado';
  fraseAleatoria: string = '';

  // Lista de frases de Einstein
    frases: string[] = [
        '"Plantear nuevas preguntas, nuevas posibilidades, considerar los viejos problemas desde un nuevo ángulo, requiere imaginación creativa y marca un avance real en la ciencia."',
        '"Hablo a todos de la misma forma, ya sea el basurero o el presidente de la universidad"',
        '"La soledad es dolorosa cuando uno es joven, pero muy agradable cuando uno es más maduro"',
        '"El misterio es la cosa más bonita que podemos experimentar. Es la fuente de todo arte y ciencia verdadera"',
        '"La mente humana no es capaz de concebir la cuarta dimensión, así que, ¿cómo puede concebir a Dios? Para quien mil años y mil dimensiones son sólo una"',
        '"La distinción entre el pasado, presente y futuro es sólo una ilusión obstinadamente persistente"',
        '"Si quieres que tus niños sean inteligentes, léeles cuentos de hadas. Si quieres que sean más inteligentes, léeles más cuentos de hadas"',
        '"Nadie puede leer el Gospel sin sentir la presencia de Jesús"',
        '"Es extraño ser conocido tan universalmente y aún así estar tan solo"',
        '"Todo debe ser hecho tan simple como se pueda pero no más simple"',
        '"No entiendes realmente algo a menos que seas capaz de explicárselo a tu abuela"',
        '"Vivo en esa soledad dolorosa en la juventud pero deliciosa en la madurez"',
        '"Todos somos muy ignorantes. Lo que ocurre es que no todos ignoramos las mismas cosas"',
        '"El valor del producto se halla en la producción"',
        '"La manera en que están tratando de curar a las personas es tan lenta que, para el momento cuando encuentren la cura, las personas ya habrán desaparecido. Eso no es muy eficiente."',
        '"Nosotros, los mortales, logramos la inmortalidad en las cosas que creamos en común y que quedan después de nosotros"',
        '"Todas las religiones, artes y ciencias son ramas del mismo árbol"',
        '"El valor de un hombre debería verse en lo que da y no en lo que es capaz de recibir"',
        '"La ciencia sin religión es coja, la religión sin la ciencia es ciega"',
        '"No todo lo que puede ser contado cuenta, y no todo lo que cuenta puede ser contado"',
        '"El don de la fantasía ha significado más para mí que mi talento por absorber conocimientos positivos."',
        '"Una perfección de medios y confusión de metas parece ser nuestro principal problema"',
        '"Somos arquitectos de nuestro propio destino"',
        '"Los intelectuales resuelven problemas, los genios los previenen"',
        '"Todos deben ser respetados como individuos, pero nadie idolatrado"',
        '"Hay una fuerza motriz más poderosa que el vapor, la electricidad y la energía atómica: la voluntad"',
        '"¡Triste época la nuestra! Es más fácil desintegrar un átomo que un prejuicio"',
        '"En tiempos de crisis la imaginación es más efectiva que el intelecto"',
        '"La formulación de un problema, es más importante que su solución"',
        '"Si A es el éxito en la vida, entonces A = X + Y + Z. Donde X es trabajo, Y es placer y Z es mantener la boca cerrada"',
        '"Tras el fracaso de la humanidad en el uso y control de las otras fuerzas del universo, que se han vuelto contra nosotros, es urgente que nos alimentemos de otra clase de energía."',
        '"Mi no creencia en la existencia de un Dios no es filosófica en lo absoluto"',
        '"El crecimiento intelectual debe comenzar solo en el nacimiento y solo cesar con la muerte"',
        '"Sin una profunda reflexión uno sabe de la vida diaria que existe para otras personas"',
        '"La monotonía y la soledad de una vida tranquila estimula la mente creativa"',
        '"Debemos admirar con humildad la hermosa armonía de la estructura de este mundo hasta donde por los momentos podemos reconocerlo. Y eso es todo"',
        '"Es imposible concebir la paz cuando cada acción que se toma es con la perspectiva de un posible futuro conflicto"',
        '"No sé con qué armas se luchará la III Guerra Mundial, pero la IV Guerra Mundial será luchada con palos y piedras"',
        '"La fuente más importante de uranio se encuentra en el Congo belga"',
        '"El azar no existe; Dios no juega a los dados"',
        '"Veo un patrón, pero mi imaginación no puede visualizar el arquitecto de ese patrón"',
        '"Esta vida es el resultado de causa y efecto, no lo que supuestamente se haya allá, en la recompensa celestial"',
        '"¿Serías tan amable de decirme si estás tomando posición en esta guerra?"',
        '"La memoria es la inteligencia de los tontos"',
        '"Cuando los científicos buscaban una teoría unificada del universo olvidaron la más invisible y poderosa de las fuerzas"',
        '"La ciencia sólo puede cerciorarse de lo que es, no de lo que debería ser"',
        '"Estoy realmente muy agradecido con ustedes por permitirme expresarme aquí hoy, como hombre, como Europeo y como herramienta"',
        '"La información no es conocimiento"',
        '"No puede ser mi deber el tener que buscar un conducto entre la nación que, por muchos años me ha considerado como su propiedad"',
        '"Desde el punto de vista de un sacerdote jesuita siempre he sido, y siempre seré: un ateo"',
        '"La más bella y profunda emoción religiosa que podemos experimentar, es la sensación de lo místico"',
        '"Las místicas creencias de nuestros tiempos que se muestran así mismas en la corriente creciente de aquello conocido como filosofía y espiritualismo es para mí no más que un síntoma de debilidad y confusión"',
        '"No soy un ateo, tampoco creo que pueda ser llamado panteísta"',
        '"No puedo creer entonces en este concepto de un Dios antropomórfico quien tiene el poder de interferir en las leyes naturales"',
        '"Prefiero una actitud de humildad que se corresponda a la debilidad de nuestra capacidad intelectual para comprender la naturaleza de nuestro propio ser"'
    ];

  ngOnInit(): void {
    const user = localStorage.getItem('user');
    if (user) this.usuarioConectado = user;

    // Elegir una frase aleatoria al cargar
    this.fraseAleatoria = this.obtenerFraseAleatoria();
  }

  // Devuelve una frase aleatoria distinta a la actual (si hay más de 1)
  obtenerFraseAleatoria(): string {
    if (this.frases.length === 0) return '';
    if (this.frases.length === 1) return this.frases[0];

    let nuevaFrase = this.fraseAleatoria;
    // Repetir hasta que sea distinta a la actual
    while (nuevaFrase === this.fraseAleatoria) {
      const indice = Math.floor(Math.random() * this.frases.length);
      nuevaFrase = this.frases[indice];
    }
    return nuevaFrase;
  }

  // Cambiar la frase al hacer clic (opcional)
  cambiarFrase(): void {
    this.fraseAleatoria = this.obtenerFraseAleatoria();
  }
}