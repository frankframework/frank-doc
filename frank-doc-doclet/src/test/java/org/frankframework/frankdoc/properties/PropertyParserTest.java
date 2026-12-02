package org.frankframework.frankdoc.properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;

import org.junit.jupiter.api.Test;

class PropertyParserTest {

	private static List<Group> parse(String input) {
		return new PropertyParser().parse(new StringReader(input));
	}

	@Test
	void parsesGroupWithPropertiesAndDescriptions() {
		String input = """
			####
			#### Statistics

			## Class boundaries for StatisticsKeeper. [milliseconds]
			## These map to percentiles in exported metrics
			Statistics.boundaries=100,1000,2000,10000

			## number of days statistics are kept on the filesystem
			statistics.retention=42

			## cron pattern to be used by dump statistics
			statistics.cron=0 45 23 * * ?

			statistics.size=true
			####
			""";

		List<Group> groups = parse(input);

		assertEquals(1, groups.size());
		Group group = groups.getFirst();
		assertEquals("Statistics", group.getName());
		assertEquals(4, group.getProperties().size());

		Property boundaries = group.getProperties().getFirst();
		assertEquals("Statistics.boundaries", boundaries.getName());
		assertEquals("100,1000,2000,10000", boundaries.getDefaultValue());
		assertEquals("Class boundaries for StatisticsKeeper. [milliseconds]\nThese map to percentiles in exported metrics", boundaries.getDescription());

		Property cron = group.getProperties().get(2);
		assertEquals("statistics.cron", cron.getName());
		assertEquals("0 45 23 * * ?", cron.getDefaultValue());

		Property size = group.getProperties().get(3);
		assertEquals("statistics.size", size.getName());
		assertEquals("true", size.getDefaultValue());
		assertNull(size.getDescription());
	}

	@Test
	void groupWithoutPropertiesIsNotReturned() {
		assertTrue(parse("#### Empty\n####\n").isEmpty());
		assertTrue(parse("").isEmpty());
	}

	@Test
	void danglingCommentsAreNotAddedToFirstProperty() {
		String input = """
			#### Metrics export
			## Micrometer registries. Set management.metrics.export.<name>.enabled=true to turn one on.
			## Local is on by default (Frank!Console statistics). Prometheus scrapes GET /metrics/prometheus.
			## Also exported: JVM memory/threads/GC/CPU/classloader, Log4j2, disk of log.dir, and per-pipe duration/size.

			## Keep the in-process local registry (Frank!Console statistics).
			management.metrics.export.local.enabled=true
			####
			""";

		List<Group> parsedGroups = parse(input);
		assertEquals("Keep the in-process local registry (Frank!Console statistics).", parsedGroups.getFirst().getProperties().getFirst().getDescription());
	}
}
