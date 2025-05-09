package sk.tuke.gamestudio.server.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import sk.tuke.gamestudio.pexeso.core.Field;

import java.util.Date;

//napisem do googlu /pexeso, ide dopyt na server,
// controller tento zacne vykonavat metodu pexeso, ktora povie ze zober sablonu pexeso,
// spusti sa sablonovaci stroj,
// ktory zacne tlacit zhora nadol co je v sablone

@Controller
@RequestMapping("/pexeso") //odchytava tuto adresu
public class PexesoController {
    private Field field = new Field(6, 6);

    @RequestMapping
    public String pexeso(){
        return "pexeso";
    }

    public String getCurrentTime(){
        return new Date().toString();
    }

    public String getHtmlField(){
        StringBuilder sb = new StringBuilder();
        sb.append("<table>\n");
        for(int row = 0; row<field.getRowCount(); row++){
            sb.append("<tr>\n");
            for(int column = 0; column<field.getColumnCount(); column++){
                var tile = field.getTile(row, column);
                sb.append("<td>\n");
                sb.append("<img src='/images/pexeso/numberOne.png'>");
                sb.append("</td>\n");
            }
            sb.append("</tr>\n");
        }
        sb.append("</table>\n");
        return sb.toString();
    }
}
