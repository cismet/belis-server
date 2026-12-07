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
package de.cismet.belis2.server.action;

import Sirius.server.localserver.attribute.MemberAttributeInfo;
import Sirius.server.middleware.interfaces.domainserver.MetaService;
import Sirius.server.middleware.interfaces.domainserver.MetaServiceStore;
import Sirius.server.middleware.types.MetaClass;
import Sirius.server.newuser.User;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import java.text.SimpleDateFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import de.cismet.belis2.server.utils.BelisServerResources;
import de.cismet.belis2.server.utils.VkMailConfigJson;

import de.cismet.cids.server.actions.CsvExportServerAction;
import de.cismet.cids.server.actions.ServerAction;
import de.cismet.cids.server.actions.ServerActionParameter;
import de.cismet.cids.server.actions.UserAwareServerAction;

import de.cismet.cids.utils.serverresources.ServerResourcesLoader;

import de.cismet.connectioncontext.AbstractConnectionContext;
import de.cismet.connectioncontext.ConnectionContext;

import de.cismet.tools.FileUtils;

/**
 * DOCUMENT ME!
 *
 * @author   therter
 * @version  $Revision$, $Date$
 */
@org.openide.util.lookup.ServiceProvider(service = ServerAction.class)
public class CreateBackupDataAction implements UserAwareServerAction, MetaServiceStore {

    //~ Static fields/initializers ---------------------------------------------

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(CreateBackupDataAction.class);
    private static final ConnectionContext CC = ConnectionContext.create(
            AbstractConnectionContext.Category.ACTION,
            "CreateBackupDataAction");
    public static final String DOMAIN = "BELIS2";
    public static final String TASK_NAME = "CreateBackupDataAction";
    private static final String BACKUP_ZIP_DIRECTORY = "/tmp/";

    //~ Instance fields --------------------------------------------------------

    private User user;
    private MetaService metaService;

    //~ Constructors -----------------------------------------------------------

    /**
     * Creates a new CreateBackupDataAction object.
     */
    public CreateBackupDataAction() {
    }

    //~ Methods ----------------------------------------------------------------

    @Override
    public User getUser() {
        return user;
    }

    @Override
    public void setUser(final User user) {
        this.user = user;
    }

    @Override
    public void setMetaService(final MetaService metaService) {
        this.metaService = metaService;
    }

    @Override
    public MetaService getMetaService() {
        return metaService;
    }

    @Override
    public Object execute(final Object body, final ServerActionParameter... params) {
        try {
            final MetaClass[] metaClass = metaService.getClasses(user, CC);
            final List<MetaClass> metaClassesWithAttribute = new LinkedList<>();

            for (final MetaClass mClass : metaClass) {
                if (!mClass.getAttributeByName("Queryable").isEmpty()) {
                    metaClassesWithAttribute.add(mClass);
                }
            }

            final File backupDir = Files.createTempDirectory("belisBackup").toFile();

            for (final MetaClass mc : metaClassesWithAttribute) {
                final List<MemberAttributeInfo> allAttributes = getAttributesFromClass(mc);

                final List<String> columnNames = new ArrayList<>();
                final List<String> fields = new ArrayList<>();

                for (final MemberAttributeInfo mai : allAttributes) {
                    columnNames.add(mai.getName());
                    fields.add(mai.getFieldName());
                }

                final ServerActionParameter[] paras = new ServerActionParameter[] {
                        new ServerActionParameter<>(
                            CsvExportServerAction.ParameterType.COLUMN_NAMES.toString(),
                            columnNames),
                        new ServerActionParameter<>(
                            CsvExportServerAction.ParameterType.FIELDS.toString(),
                            fields),
                        new ServerActionParameter<>(
                            CsvExportServerAction.ParameterType.WHERE.toString(),
                            "true"),
                        new ServerActionParameter<>(
                            CsvExportServerAction.ParameterType.DATE_FORMAT.toString(),
                            "dd.MM.yy"),
                        new ServerActionParameter<>(
                            CsvExportServerAction.ParameterType.BOOLEAN_YES.toString(),
                            "ja"),
                        new ServerActionParameter<>(
                            CsvExportServerAction.ParameterType.BOOLEAN_NO.toString(),
                            "nein"),
                        new ServerActionParameter<>(CsvExportServerAction.ParameterType.DISTINCT_ON.toString(), "id"),
                        new ServerActionParameter<>(CsvExportServerAction.ParameterType.CHARSET.toString(),
                            "ISO-8859-1"),
                    };

                final CsvExportServerAction csvExportAction = new CsvExportServerAction();
                csvExportAction.setMetaService(metaService);
                csvExportAction.setUser(getUser());
                final byte[] csvAsBytes = (byte[])csvExportAction.execute(mc.getTableName(), paras);

                Files.write(new File(backupDir, mc.getName() + ".csv").toPath(), csvAsBytes);
            }

            final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            final Date today = new Date();

            final File backupFile = new File(BACKUP_ZIP_DIRECTORY + "belisBackup" + formatter.format(today) + ".zip");
            FileUtils.zipDirectory(backupDir, backupFile);

            try {
                final VkMailConfigJson mailConfig =
                    new ObjectMapper().readValue(ServerResourcesLoader.getInstance().loadText(
                            BelisServerResources.BACKUP_MAIL_JSON.getValue()),
                        VkMailConfigJson.class);

                // copy the zip file to the storage place
                final File file = new File(mailConfig.getFilePath(), backupFile.getName());
                Files.copy(backupFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);

                final String cmdTemplate = mailConfig.getCmdTemplate();
                final String link = mailConfig.getLinkTemplate().replace("<file>", file.getName());

                sendMail(cmdTemplate, link);
            } catch (final Exception ex) {
                LOG.error("Error while sending backup mail", ex);
            }

            return true;
        } catch (final Exception ex) {
            final String message = "error while creating backup()";
            LOG.error(message, ex);
            return ex;
        }
    }

    /**
     * DOCUMENT ME!
     *
     * @param   cmdTemplate  DOCUMENT ME!
     * @param   link         DOCUMENT ME!
     *
     * @throws  Exception  DOCUMENT ME!
     */
    public static void sendMail(final String cmdTemplate, final String link) throws Exception {
        if (cmdTemplate != null) {
            final String cmd = cmdTemplate.replace("<link>", link) + ";";

            LOG.info(String.format("executing sendMail CMD: %s", cmd));

            final String sendmailOut = executeCmd(cmd);

            LOG.info(String.format("sendemail output: %s", sendmailOut));
        } else {
            LOG.error("Cannot send backup mail. template is null");
        }
    }

    /**
     * DOCUMENT ME!
     *
     * @param   cmd  DOCUMENT ME!
     *
     * @return  DOCUMENT ME!
     *
     * @throws  Exception  DOCUMENT ME!
     */
    private static String executeCmd(final String cmd) throws Exception {
        final ProcessBuilder builder = new ProcessBuilder("/bin/sh", "-c", cmd);
        builder.redirectErrorStream(true);

        final Process process = builder.start();
        final InputStream is = process.getInputStream();
        final String ausgabe_is = IOUtils.toString(new InputStreamReader(is));
        String ausgabe = "";

        if ((ausgabe_is != null) && (ausgabe_is.length() > 0)) {
            ausgabe += ausgabe_is + "\n";
        }

        final int status = process.waitFor();

        if (status != 0) {
            LOG.error("Could not send mail. Error code " + status);
        }

        return ausgabe;
    }

    /**
     * DOCUMENT ME!
     *
     * @param   metaClass  DOCUMENT ME!
     *
     * @return  DOCUMENT ME!
     */
    public static List<MemberAttributeInfo> getAttributesFromClass(final MetaClass metaClass) {
        final HashMap map = metaClass.getMemberAttributeInfos();
        final List<MemberAttributeInfo> attributes = new ArrayList<>(map.size());
        for (final Object o : map.entrySet()) {
            final MemberAttributeInfo mai = (MemberAttributeInfo)((java.util.Map.Entry)o).getValue();
            if (!mai.isExtensionAttribute()) {
                attributes.add(mai);
            }
        }
        return attributes;
    }

    @Override
    public String getTaskName() {
        return TASK_NAME;
    }
}
