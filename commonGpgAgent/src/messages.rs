//! Auto-generated protobuf message types and convenience re-exports.

pub mod proto {
    include!(concat!(env!("OUT_DIR"), "/keyvault.gpgagent.rs"));
}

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
