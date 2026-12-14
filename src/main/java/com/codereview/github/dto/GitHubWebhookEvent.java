package com.codereview.github.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class GitHubWebhookEvent {

    private String action;
    private Repository repository;
    private PullRequest pullRequest;
    private Sender sender;

    @JsonCreator
    public GitHubWebhookEvent(
            @JsonProperty("action") String action,
            @JsonProperty("repository") Repository repository,
            @JsonProperty("pull_request") PullRequest pullRequest,
            @JsonProperty("sender") Sender sender) {
        this.action = action;
        this.repository = repository;
        this.pullRequest = pullRequest;
        this.sender = sender;
    }

    public String getAction() {
        return action;
    }

    public Repository getRepository() {
        return repository;
    }

    public PullRequest getPullRequest() {
        return pullRequest;
    }

    public Sender getSender() {
        return sender;
    }

    public static class Repository {
        private Long id;
        private String name;
        private String fullName;
        private String cloneUrl;
        private String defaultBranch;

        @JsonCreator
        public Repository(
                @JsonProperty("id") Long id,
                @JsonProperty("name") String name,
                @JsonProperty("full_name") String fullName,
                @JsonProperty("clone_url") String cloneUrl,
                @JsonProperty("default_branch") String defaultBranch) {
            this.id = id;
            this.name = name;
            this.fullName = fullName;
            this.cloneUrl = cloneUrl;
            this.defaultBranch = defaultBranch;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getFullName() {
            return fullName;
        }

        public String getCloneUrl() {
            return cloneUrl;
        }

        public String getDefaultBranch() {
            return defaultBranch;
        }
    }

    public static class PullRequest {
        private Long id;
        private Long number;
        private String title;
        private String state;
        private Head head;
        private Base base;

        @JsonCreator
        public PullRequest(
                @JsonProperty("id") Long id,
                @JsonProperty("number") Long number,
                @JsonProperty("title") String title,
                @JsonProperty("state") String state,
                @JsonProperty("head") Head head,
                @JsonProperty("base") Base base) {
            this.id = id;
            this.number = number;
            this.title = title;
            this.state = state;
            this.head = head;
            this.base = base;
        }

        public Long getId() {
            return id;
        }

        public Long getNumber() {
            return number;
        }

        public String getTitle() {
            return title;
        }

        public String getState() {
            return state;
        }

        public Head getHead() {
            return head;
        }

        public Base getBase() {
            return base;
        }

        public static class Head {
            private String sha;
            private String ref;
            private Repository repo;

            @JsonCreator
            public Head(
                    @JsonProperty("sha") String sha,
                    @JsonProperty("ref") String ref,
                    @JsonProperty("repo") Repository repo) {
                this.sha = sha;
                this.ref = ref;
                this.repo = repo;
            }

            public String getSha() {
                return sha;
            }

            public String getRef() {
                return ref;
            }

            public Repository getRepo() {
                return repo;
            }
        }

        public static class Base {
            private String sha;
            private String ref;
            private Repository repo;

            @JsonCreator
            public Base(
                    @JsonProperty("sha") String sha,
                    @JsonProperty("ref") String ref,
                    @JsonProperty("repo") Repository repo) {
                this.sha = sha;
                this.ref = ref;
                this.repo = repo;
            }

            public String getSha() {
                return sha;
            }

            public String getRef() {
                return ref;
            }

            public Repository getRepo() {
                return repo;
            }
        }
    }

    public static class Sender {
        private String login;
        private Long id;

        @JsonCreator
        public Sender(
                @JsonProperty("login") String login,
                @JsonProperty("id") Long id) {
            this.login = login;
            this.id = id;
        }

        public String getLogin() {
            return login;
        }

        public Long getId() {
            return id;
        }
    }
}
