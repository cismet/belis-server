/***************************************************
*
* cismet GmbH, Saarbruecken, Germany
*
*              ... and it just works.
*
****************************************************/
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package de.cismet.belis2.server.utils;

/**
 * DOCUMENT ME!
 *
 * @author   simmerts
 * @version  $Revision$, $Date$
 */
public class VkMailConfigJson {

    //~ Instance fields --------------------------------------------------------

    private String cmdTemplate;
    private String linkTemplate;
    private String filePath;

    //~ Constructors -----------------------------------------------------------

    /**
     * Creates a new VkMailConfigJson object.
     */
    public VkMailConfigJson() {
    }

    /**
     * Creates a new VkMailConfigJson object.
     *
     * @param  cmdTemplate  DOCUMENT ME!
     */
    public VkMailConfigJson(final String cmdTemplate) {
        this.cmdTemplate = cmdTemplate;
    }

    //~ Methods ----------------------------------------------------------------

    /**
     * DOCUMENT ME!
     *
     * @return  the filePath
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * DOCUMENT ME!
     *
     * @param  filePath  the filePath to set
     */
    public void setFilePath(final String filePath) {
        this.filePath = filePath;
    }

    /**
     * DOCUMENT ME!
     *
     * @return  the cmdTemplate
     */
    public String getCmdTemplate() {
        return cmdTemplate;
    }

    /**
     * DOCUMENT ME!
     *
     * @param  cmdTemplate  the cmdTemplate to set
     */
    public void setCmdTemplate(final String cmdTemplate) {
        this.cmdTemplate = cmdTemplate;
    }

    /**
     * DOCUMENT ME!
     *
     * @return  the cmdTemplate
     */
    public String getLinkTemplate() {
        return linkTemplate;
    }

    /**
     * DOCUMENT ME!
     *
     * @param  linkTemplate  the linkTemplate to set
     */
    public void setLinkTemplate(final String linkTemplate) {
        this.linkTemplate = linkTemplate;
    }

    @Override
    public boolean equals(final Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}
