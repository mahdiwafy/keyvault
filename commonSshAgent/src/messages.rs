//! Auto-generated protobuf message types and convenience wrappers.

/// Include the generated protobuf code.
pub mod proto {
    include!(concat!(env!("OUT_DIR"), "/keyvault.sshagent.rs"));
}

// Re-export the main types for convenience.
pub use proto::*;

// The caller, handshake and error messages are generated once, in
// keyvault-agent-proto.
pub use keyvault_agent_proto::{
    AuthenticateRequest, AuthenticateResponse, CallerAuthorization,
    CallerAuthorizationEvidenceSource, CallerAuthorizationSubject, CallerAuthorizationSubjectKind,
    CallerIdentity, ErrorCode, ErrorResponse,
};

#[cfg(test)]
mod fixtures;
