/***************************************************
*
* cismet GmbH, Saarbruecken, Germany
*
*              ... and it just works.
*
****************************************************/
package de.cismet.belis2.server.utils;

import java.util.Properties;

import de.cismet.cids.utils.serverresources.ServerResourcesLoader;

/**
 * DOCUMENT ME!
 *
 * @author   therter
 * @version  $Revision$, $Date$
 */
public class BelisBackupMailProperties extends Properties {

    //~ Constructors -----------------------------------------------------------

    /**
     * Creates a new BelisBackupMailProperties object.
     *
     * @throws  Exception  DOCUMENT ME!
     */
    private BelisBackupMailProperties() throws Exception {
        super(ServerResourcesLoader.getInstance().loadProperties(
                BelisServerResources.BACKUP_MAIL_PROPERTIES.getValue()));
    }

    //~ Methods ----------------------------------------------------------------

    /**
     * DOCUMENT ME!
     *
     * @return  DOCUMENT ME!
     */
    public String getCmdTemplate() {
        return getProperty("cmdTemplate");
    }

    /**
     * DOCUMENT ME!
     *
     * @return  DOCUMENT ME!
     */
    public String getLinkTemplate() {
        return getProperty("linkTemplate");
    }

    /**
     * DOCUMENT ME!
     *
     * @return  DOCUMENT ME!
     */
    public String getFilePath() {
        return getProperty("filePath");
    }

    /**
     * DOCUMENT ME!
     *
     * @return  DOCUMENT ME!
     *
     * @throws  Exception  DOCUMENT ME!
     */
    public static BelisBackupMailProperties load() throws Exception {
        return new BelisBackupMailProperties();
    }
}
