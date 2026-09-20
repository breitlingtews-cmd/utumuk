package com.utum.transfer.domain.dto.drillingExplorationCatalog;

import com.itextpdf.text.DocumentException;
import com.utum.transfer.domain.dto.templateData.Template;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;

/**
 * @ClassName WriteDoc
 * @Description TODO
 * @author pxp
 * @Date 2022/7/21 9:37
 * @Version 1.0
 **/
@Component
public abstract class WriteDoc {
    public abstract File entrance(List<Template> templates) throws IOException, URISyntaxException, DocumentException;
}
