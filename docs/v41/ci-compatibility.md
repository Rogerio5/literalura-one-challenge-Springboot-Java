# CI compatibility correction

Run 48432174835, job 148761401604: existing real integration and benchmark passed; Kafka client installation failed on CPython 3.14 because pip fell back to a source build without librdkafka headers. Full Compose and final audit were skipped. Pin setup-python to the verified v5 commit, select Python 3.12, require a binary wheel and assert the imported client version. Strict scan and acceptance gates remain unchanged. New CI approval pending.
