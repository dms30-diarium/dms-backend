package se.dms.diarium.backend.sequencer.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.nuxeo.ecm.core.api.NuxeoException;
import org.nuxeo.ecm.core.uidgen.UIDGeneratorService;
import org.nuxeo.ecm.core.uidgen.UIDSequencer;
import org.nuxeo.elasticsearch.seqgen.ESUIDSequencer;
import org.nuxeo.runtime.api.Framework;
import org.nuxeo.runtime.model.DefaultComponent;

public class SequencerService extends DefaultComponent {
    private static final Logger log = LogManager.getLogger(SequencerService.class);

    public long getNextId(String sequencerName, String seqId) {
        UIDGeneratorService service = Framework.getService(UIDGeneratorService.class);
        if (service == null) {
            throw new NuxeoException("UIDGeneratorService service not found ... !");
        }
        UIDSequencer seq = service.getSequencer(sequencerName);

        if (seq == null || !seq.getClass().isAssignableFrom(ESUIDSequencer.class)) {
            throw new NuxeoException("UIDSequencer '" + sequencerName + "' not found ... !");
        }

        return seq.getNextLong(seqId);
    }

}