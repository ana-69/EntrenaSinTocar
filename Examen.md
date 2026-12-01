Marco: 

width: 393px;
height: 852px;

background: #FFF;
Título

;align-self: stretch

color: #000;
text-align: center;
font-family: Inter;
font-size: 36px;
font-style: normal;
font-weight: 700;
line-height: normal;

Mensaje bienvenida:

height: 87px;
align-self: stretch;

color: #000;
font-family: Inter;
font-size: 24px;
font-style: normal;
font-weight: 400;
line-height: normal;

Consejos:

display: flex;
height: 87px;
padding: 10px 12px;
justify-content: center;
align-items: center;
gap: 12px;
align-self: stretch;

border-radius: 12px;
background: #C8E6C9;

Text: width: 247px;
height: 40px;
flex-shrink: 0;

color: #1B5E20;
font-family: Inter;
font-size: 20px;
font-style: normal;
font-weight: 400;
line-height: normal;

Iconos: width: 30px;
height: 30px;
flex-shrink: 0;
aspect-ratio: 1/1;


Botón principal:

display: flex;
width: 332px;
height: 87px;
padding: 10px 12px;
justify-content: center;
align-items: center;
gap: 12px;

border-radius: 12px;
background: #C8E6C9;

Botón secundario: 

display: flex;
width: 332px;
height: 87px;
padding: 10px 12px;
justify-content: center;
align-items: center;
gap: 12px;

border-radius: 12px;
background: #D9D9D9;

*//Hay varias cosas que no se pueden pasar directamente así en el código de kotlin, entre ellas, los colores, ya que figma te da, por ejemplo:1B5E20 y en el código sería FF1B5E20. Otra cosa que no se puede pasar tal cual, son los px que en kotlin serían .dp y en los tamaños de las letras .ds